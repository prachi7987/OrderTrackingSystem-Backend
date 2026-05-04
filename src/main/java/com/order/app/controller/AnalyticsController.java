
package com.order.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.order.app.dto.RevenueResponse;
import com.order.app.enums.OrderStatus;
import com.order.app.enums.Role;
import com.order.app.model.Order;
import com.order.app.model.OrderItem;
import com.order.app.repo.OrderRepository;
import com.order.app.repo.ProductRepository;
import com.order.app.repo.UserRepository;
import com.order.app.service.RevenueService;
import com.order.app.service.impl.RevenueServiceImpl;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")

@CrossOrigin(origins = "http://localhost:4200")
public class AnalyticsController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    @Autowired
    private RevenueService revenueService;

    public AnalyticsController(OrderRepository orderRepository,
                               UserRepository userRepository,
                               ProductRepository productRepository
                               ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }
    
    @GetMapping("/order-status")
    public ResponseEntity<Map<String, Long>> getOrderStatusAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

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
                .collect(Collectors.toList());

        Map<String, Long> statusCounts = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().toString(), Collectors.counting()));

        return ResponseEntity.ok(statusCounts);
    }


    @GetMapping
    public ResponseEntity<Map<String, Object>> getAnalyticsSummarys(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        List<Order> orders;
        if (startDateTime != null && endDateTime != null) {
            orders = orderRepository.findAll().stream()
                    .filter(o -> {
                        LocalDateTime created = o.getCreatedAt();
                        return created != null && !created.isBefore(startDateTime) && !created.isAfter(endDateTime);
                    })
                    .collect(Collectors.toList());
        } else {
            orders = orderRepository.findAll();
        }

        Map<String, Long> statusCounts = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().toString(), Collectors.counting()));

        long totalOrders = orders.size();
        long totalCustomers = (startDateTime != null && endDateTime != null)
                ? userRepository.countUsersByRoleBetweenDates(Role.CUSTOMER, startDateTime, endDateTime)
                : userRepository.countByRole(Role.CUSTOMER);

        long totalProducts = (startDateTime != null && endDateTime != null)
                ? productRepository.countByCreatedAtBetween(startDateTime, endDateTime)
                : productRepository.count();

        double totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(o -> {
                    double sum = 0.0;
                    List<OrderItem> items = o.getItems();
                    if (items != null) {
                        for (OrderItem i : items) {
                            if (i.getProduct() != null) {
                                sum += i.getQuantity() * i.getProduct().getPrice();
                            }
                        }
                    }
                    return sum;
                })
                .sum();

        Map<String, Object> response = new HashMap<>();
        response.put("statusCounts", statusCounts);
        response.put("totalOrders", totalOrders);
        response.put("totalCustomers", totalCustomers);
        response.put("totalProducts", totalProducts);
        response.put("totalRevenue", totalRevenue);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<RevenueResponse>> getMonthlyRevenue(
            @RequestParam(required = false, defaultValue = "6") int months
    ) {
        List<Order> all = orderRepository.findAll();

        Map<YearMonth, Double> revByMonth = new HashMap<>();

        for (Order o : all) {
            if (o.getStatus() != OrderStatus.DELIVERED) continue;
            if (o.getCreatedAt() == null) continue;

            YearMonth ym = YearMonth.from(o.getCreatedAt());
            double orderSum = 0.0;

            if (o.getItems() != null) {
                for (OrderItem it : o.getItems()) {
                    if (it.getProduct() != null) {
                        orderSum += it.getQuantity() * it.getProduct().getPrice();
                    }
                }
            }
            revByMonth.put(ym, revByMonth.getOrDefault(ym, 0.0) + orderSum);
        }

        List<YearMonth> monthsList = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = months - 1; i >= 0; i--) {
            monthsList.add(now.minusMonths(i));
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");

        List<RevenueResponse> resp = monthsList.stream()
                .map(ym -> new RevenueResponse(null, revByMonth.getOrDefault(ym, 0.0), ym.format(fmt)))
                .collect(Collectors.toList());


        return ResponseEntity.ok(resp);
    }

    
    @GetMapping("/download-pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        byte[] pdfBytes = revenueService.generateAnalyticsPdf(startDate, endDate);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=analytics_report.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdfBytes);
    }

}
