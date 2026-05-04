package com.order.app.service;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.Map;

import com.order.app.dto.RevenueRequest;
import com.order.app.dto.RevenueResponse;

public interface RevenueService {
	
//	public RevenueResponse calculateRevenue(RevenueRequest request);
//	
//	public ByteArrayInputStream generateRevenuePdf(RevenueRequest request);
	
    public Map<String, Object> getAnalyticsSummary(LocalDate startDate, LocalDate endDate);
    
    public byte[] generateAnalyticsPdf(LocalDate startDate, LocalDate endDate);
}
