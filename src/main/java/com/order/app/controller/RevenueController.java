package com.order.app.controller;

import com.order.app.dto.RevenueRequest;
import com.order.app.dto.RevenueResponse;
import com.order.app.model.Revenue;
import com.order.app.repo.RevenueRepository;
import com.order.app.service.RevenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/revenue")
@CrossOrigin(origins = "http://localhost:4200", allowedHeaders = "*", allowCredentials = "true")
public class RevenueController {

    @Autowired
    private RevenueService revenueService;
    @Autowired
    private RevenueRepository revenueRepository;

//    // JSON response
//    @PostMapping("/calculate")
//    public RevenueResponse calculateRevenue(@RequestBody RevenueRequest request) {
//    	System.err.println("111111111111111111111 ===> " + request);
//        return revenueService.calculateRevenue(request);
//    }
//
//    // PDF download
//    @PostMapping("/pdf")
//    public ResponseEntity<byte[]> downloadRevenuePdf(@RequestBody RevenueRequest request) {
//        ByteArrayInputStream bis = revenueService.generateRevenuePdf(request);
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.add("Content-Disposition", "inline; filename=revenue_report.pdf");
//
//        return ResponseEntity
//                .ok()
//                .headers(headers)
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(bis.readAllBytes());
//    }
//    
//    @PostMapping("/details")
//    public List<Map<String, Object>> getRevenueDetails(@RequestBody RevenueRequest request) {
//    	System.err.println("details Revanue ======================> " +request);
//        List<Revenue> revenues = revenueRepository.findByDateBetween(request.getStartDate(), request.getEndDate());
//
//        // Convert to simple list with date string and revenue
//        return (List<Map<String, Object>>) (List<?>) revenues.stream()
//                .map(r -> Map.of(
//                        "date", r.getDate().toLocalDate().toString(),
//                        "totalRevenue", r.getTotalRevenue()
//                ))
//                .toList();
//    }

}
