package com.ridezone.parking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthCheckController {
    
    @Autowired
    private DataSource dataSource;
    
    @GetMapping("/db")
    public ResponseEntity<Map<String, Object>> checkDatabaseConnection() {
        Map<String, Object> response = new HashMap<>();
        
        try (Connection connection = dataSource.getConnection()) {
            response.put("status", "✅ CONNECTED");
            response.put("database", connection.getCatalog());
            response.put("url", connection.getMetaData().getURL());
            response.put("user", connection.getMetaData().getUserName());
            response.put("valid", connection.isValid(5));
            response.put("message", "Supabase connection is working!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "❌ FAILED");
            response.put("error", e.getMessage());
            response.put("message", "Could not connect to Supabase");
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", "RideZone Parking System");
        response.put("message", "Backend is running!");
        return ResponseEntity.ok(response);
    }
}
