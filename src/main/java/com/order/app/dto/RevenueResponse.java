package com.order.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RevenueResponse {
	
	private RevenueRequest request;
	
	private Double totalRevenue;
	private String month;
	
	public RevenueResponse(RevenueRequest request, double totalRevenue, String month) {
        this.request = request;
        this.totalRevenue = totalRevenue;
        this.month = month;
    }
	
	public RevenueResponse(String requestString, Double totalRevenue) {
        this.request = new RevenueRequest(); 
        // You can parse requestString if needed
        this.totalRevenue = totalRevenue;
        this.month = month;
    }

}
