package com.order.app.invoice;

import java.awt.Color;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.order.app.dto.OrderDto;
import com.order.app.dto.OrderItemDto;


import jakarta.servlet.http.HttpServletResponse;

@Component
public class PdfGenerator {


	    public static void generateInvoice(HttpServletResponse response, OrderDto order) throws IOException {
	        
	        response.setContentType("application/pdf");
	        String headerValue = "attachment; filename=invoice_" + order.getId() + ".pdf";
	        response.setHeader("Content-Disposition", headerValue);

	       
	        Document document = new Document(PageSize.A4);
	        PdfWriter.getInstance(document, response.getOutputStream());

	        document.open();

	        Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
	        Paragraph title = new Paragraph("Invoice", titleFont);
	        title.setAlignment(Paragraph.ALIGN_CENTER);
	        document.add(title);
	        document.add(new Paragraph(" ")); // blank line

	        Font boldFont = new Font(Font.HELVETICA, 12, Font.BOLD);

	        Object createdAt = order.getCreatedAt();
	        String formattedDate;

	        if (createdAt instanceof java.time.LocalDateTime ldt) {
	            formattedDate = ldt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
	        } else if (createdAt instanceof java.util.Date d) {
	            formattedDate = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(d);
	        } else {
	            formattedDate = createdAt.toString();
	        }

	        document.add(new Paragraph("Order ID: " + order.getId(), boldFont));
	        document.add(new Paragraph("Order Date: " + formattedDate, boldFont));
	        document.add(new Paragraph("Customer ID: "+ order.getUserId(),boldFont));
	        document.add(new Paragraph("Customer: " + order.getUserName(), boldFont));
	        document.add(new Paragraph(" "));

	        PdfPTable table = new PdfPTable(4);
	        table.setWidthPercentage(100);
	        table.setSpacingBefore(10f);
	        table.setSpacingAfter(10f);

	        Font headFont = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
	        String[] headers = {"Product", "Quantity", "Price", "Total"};
	        for (String h : headers) {
	            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
	            cell.setBackgroundColor(Color.GRAY);
	            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
	            table.addCell(cell);
	        }

	        for (OrderItemDto item : order.getItems()) {
	            table.addCell(item.getProductName());
	            table.addCell(String.valueOf(item.getQuantity()));
	            table.addCell(String.valueOf(item.getUnitPrice()));
	            table.addCell(String.valueOf(item.getQuantity() * item.getUnitPrice()));
	        }

	        document.add(table);

	        Paragraph total = new Paragraph("Total Amount: " + order.getTotalAmount(), boldFont);
	        total.setAlignment(Paragraph.ALIGN_RIGHT);
	        document.add(total);

	        document.close();
	    }
	}

