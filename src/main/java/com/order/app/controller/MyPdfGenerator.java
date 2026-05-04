package com.order.app.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.dto.OrderDto;
import com.order.app.invoice.PdfGenerator;
import com.order.app.service.OrderService;

import jakarta.servlet.http.HttpServletResponse;

@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping
@RestController
public class MyPdfGenerator {
	@Autowired
	private OrderService orderService;
	
	
	@GetMapping("/orders/{orderId}/invoice")
	public void generateInvoice(@PathVariable Long orderId, HttpServletResponse response) throws IOException {
	    OrderDto order = orderService.getOrderById(orderId);
	    if (order != null) {
	        PdfGenerator.generateInvoice(response, order);
	    } else {
	        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
	    }
	}

}
