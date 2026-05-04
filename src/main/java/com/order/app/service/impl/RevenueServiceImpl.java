package com.order.app.service.impl;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.order.app.enums.OrderStatus;
import com.order.app.enums.Role;
import com.order.app.kafka.NotificationEvent;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.repo.OrderRepository;
import com.order.app.repo.ProductRepository;
import com.order.app.repo.UserRepository;
import com.order.app.service.RevenueService;



@Service
public class RevenueServiceImpl implements RevenueService{

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
//    @Autowired
//    private KafkaTemplate<String, NotificationEvent> kafkaTemplate;


    public RevenueServiceImpl(OrderRepository orderRepository,
                              UserRepository userRepository,
                              ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    // Fetch analytics data
    @Override
    public Map<String, Object> getAnalyticsSummary(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> {
                    if (startDateTime != null && endDateTime != null) {
                        LocalDateTime created = o.getCreatedAt();
                        return created != null && !created.isBefore(startDateTime) && !created.isAfter(endDateTime);
                    }
                    return true;
                })
                .toList();

        long totalOrders = orders.size();
        long totalCustomers = (startDateTime != null && endDateTime != null)
                ? userRepository.countUsersByRoleBetweenDates(Role.CUSTOMER, startDateTime, endDateTime)
                : userRepository.countByRole(Role.CUSTOMER);

        long totalProducts = (startDateTime != null && endDateTime != null)
                ? productRepository.countByCreatedAtBetween(startDateTime, endDateTime)
                : productRepository.count();

        double totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(o -> o.getItems().stream()
                        .filter(i -> i.getProduct() != null)
                        .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice())
                        .sum())
                .sum();

        Map<String, Object> response = new HashMap<>();
        response.put("totalOrders", totalOrders);
        response.put("totalCustomers", totalCustomers);
        response.put("totalProducts", totalProducts);
        response.put("totalRevenue", totalRevenue);
        
        Map<String, Integer> statusCounts = new HashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            int count = (int) orders.stream().filter(o -> o.getStatus() == status).count();
            statusCounts.put(status.name(), count);
        }
        response.put("statusCounts", statusCounts);

        return response;
    }

    @Override
    public byte[] generateAnalyticsPdf(LocalDate startDate, LocalDate endDate) {
        try {
            // --- Default date range if null ---
            if (startDate == null) startDate = LocalDate.now().minusMonths(6);
            if (endDate == null) endDate = LocalDate.now();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // --- Fetch analytics data ---
            Map<String, Object> analyticsData = getAnalyticsSummary(startDate, endDate);
            Map<String, Integer> statusCounts = (Map<String, Integer>) analyticsData.get("statusCounts");

            // --- Fonts ---
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont italicFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);

            // --- Title ---
            Paragraph title = new Paragraph("📊 Analytics Report")
                    .setFont(boldFont)
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // --- Date Range Table ---
            Table dateTable = new Table(2).useAllAvailableWidth();
            dateTable.addCell(new Cell().add(new Paragraph("Start Date:").setFont(boldFont)));
            dateTable.addCell(new Cell().add(new Paragraph(startDate.toString()).setFont(regularFont)));
            dateTable.addCell(new Cell().add(new Paragraph("End Date:").setFont(boldFont)));
            dateTable.addCell(new Cell().add(new Paragraph(endDate.toString()).setFont(regularFont)));
            dateTable.setMarginBottom(20);
            document.add(dateTable);

            // --- Analytics Summary Table ---
            Table summaryTable = new Table(2).useAllAvailableWidth();
            summaryTable.addCell(new Cell().add(new Paragraph("Total Orders").setFont(boldFont)));
            summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(analyticsData.get("totalOrders"))).setFont(regularFont)));
            summaryTable.addCell(new Cell().add(new Paragraph("Total Customers").setFont(boldFont)));
            summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(analyticsData.get("totalCustomers"))).setFont(regularFont)));
            summaryTable.addCell(new Cell().add(new Paragraph("Total Products").setFont(boldFont)));
            summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(analyticsData.get("totalProducts"))).setFont(regularFont)));
            summaryTable.addCell(new Cell().add(new Paragraph("Total Revenue").setFont(boldFont)));
            summaryTable.addCell(new Cell().add(new Paragraph("₹" + analyticsData.get("totalRevenue")).setFont(regularFont)));

            // --- Status Counts ---
            summaryTable.addCell(new Cell(1, 2).add(new Paragraph("Order Status Counts").setFont(boldFont).setTextAlignment(TextAlignment.CENTER)));
            String[] statuses = {"PLACED", "PACKED", "SHIPPED", "DELIVERED", "CANCELLED"};
            for (String status : statuses) {
                summaryTable.addCell(new Cell().add(new Paragraph(status).setFont(boldFont)));
                summaryTable.addCell(new Cell().add(new Paragraph(String.valueOf(statusCounts.getOrDefault(status, 0))).setFont(regularFont)));
            }

            summaryTable.setMarginBottom(20);
            document.add(summaryTable);

            // --- Footer ---
            Paragraph footer = new Paragraph("Generated by Order Management System")
                    .setFont(italicFont)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT);
            document.add(footer);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new byte[0];
        }
    }


}
