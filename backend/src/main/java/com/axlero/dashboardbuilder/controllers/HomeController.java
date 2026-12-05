package com.axlero.dashboardbuilder.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    private final JdbcTemplate jdbcTemplate;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public HomeController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String homeHtml() {
        boolean dbConnected = false;
        int salesCount = 0;
        int userCount = 0;
        String dbVersion = "PostgreSQL (Supabase)";

        try {
            salesCount = jdbcTemplate.queryForObject("SELECT count(*) FROM sales_data", Integer.class);
            userCount = jdbcTemplate.queryForObject("SELECT count(*) FROM users", Integer.class);
            String rawVersion = jdbcTemplate.queryForObject("SELECT version()", String.class);
            if (rawVersion != null && rawVersion.contains(" ")) {
                String[] parts = rawVersion.split("\\s+");
                if (parts.length >= 2) {
                    dbVersion = parts[0] + " " + parts[1] + " (Supabase Cloud)";
                }
            }
            dbConnected = true;
        } catch (Exception ignored) {
        }

        String statusColor = dbConnected ? "#4ade80" : "#f87171";
        String statusText = dbConnected ? "Connected (Supabase Cloud)" : "Disconnected";
        String safeUrl = datasourceUrl != null ? datasourceUrl.replaceAll("\\?.*$", "") : "N/A";

        String template = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Dashboard Builder API - Backend Status</title>
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background: #0f172a;
                        color: #f8fafc;
                        margin: 0;
                        padding: 40px 20px;
                        display: flex;
                        justify-content: center;
                    }
                    .container {
                        max-width: 680px;
                        width: 100%%;
                        background: #1e293b;
                        border: 1px solid #334155;
                        border-radius: 16px;
                        padding: 36px;
                        box-shadow: 0 20px 40px rgba(0,0,0,0.4);
                    }
                    .badge-online {
                        display: inline-flex;
                        align-items: center;
                        gap: 8px;
                        background: rgba(34, 197, 94, 0.15);
                        color: #4ade80;
                        padding: 6px 14px;
                        border-radius: 20px;
                        font-size: 0.85rem;
                        font-weight: 600;
                        border: 1px solid rgba(34, 197, 94, 0.3);
                    }
                    .badge-dot {
                        width: 8px;
                        height: 8px;
                        background: #22c55e;
                        border-radius: 50%;
                        box-shadow: 0 0 10px #22c55e;
                    }
                    h1 {
                        font-size: 1.8rem;
                        margin: 16px 0 8px 0;
                        color: #ffffff;
                    }
                    p.sub {
                        color: #94a3b8;
                        margin: 0 0 24px 0;
                        font-size: 0.95rem;
                    }
                    .info-box {
                        background: #0f172a;
                        border: 1px solid #334155;
                        border-radius: 10px;
                        padding: 16px 20px;
                        margin-bottom: 20px;
                    }
                    .info-row {
                        display: flex;
                        justify-content: space-between;
                        padding: 8px 0;
                        border-bottom: 1px solid #1e293b;
                        font-size: 0.9rem;
                    }
                    .info-row:last-child {
                        border-bottom: none;
                    }
                    .info-label {
                        color: #94a3b8;
                    }
                    .info-value {
                        color: #f1f5f9;
                        font-weight: 600;
                    }
                    .btn-group {
                        display: flex;
                        gap: 12px;
                        margin-top: 24px;
                    }
                    .btn {
                        flex: 1;
                        text-align: center;
                        padding: 12px 18px;
                        border-radius: 8px;
                        font-weight: 600;
                        font-size: 0.9rem;
                        text-decoration: none;
                        transition: all 0.2s;
                    }
                    .btn-primary {
                        background: #6366f1;
                        color: #ffffff;
                    }
                    .btn-primary:hover {
                        background: #4f46e5;
                    }
                    .btn-secondary {
                        background: #334155;
                        color: #f8fafc;
                    }
                    .btn-secondary:hover {
                        background: #475569;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="badge-online">
                        <span class="badge-dot"></span> Backend Live &amp; Healthy
                    </div>
                    <h1>Axlero Dashboard Builder Backend</h1>
                    <p class="sub">Spring Boot 3.2.5 REST API permanently connected to Supabase PostgreSQL</p>

                    <div class="info-box">
                        <div class="info-row">
                            <span class="info-label">Database Status:</span>
                            <span class="info-value" style="color: {{STATUS_COLOR}};">{{STATUS_TEXT}}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Database Engine:</span>
                            <span class="info-value">{{DB_VERSION}}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Datasource URL:</span>
                            <span class="info-value">{{DATASOURCE_URL}}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Sales Records (sales_data):</span>
                            <span class="info-value">{{SALES_COUNT}} rows</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">Registered Users:</span>
                            <span class="info-value">{{USER_COUNT}} accounts</span>
                        </div>
                    </div>

                    <div class="btn-group">
                        <a href="{{FRONTEND_URL}}" class="btn btn-primary" target="_blank">Open React App</a>
                        <a href="/swagger-ui/index.html" class="btn btn-secondary">Open Swagger API Docs</a>
                    </div>
                </div>
            </body>
            </html>
            """;

        return template
                .replace("{{STATUS_COLOR}}", statusColor)
                .replace("{{STATUS_TEXT}}", statusText)
                .replace("{{DB_VERSION}}", dbVersion)
                .replace("{{DATASOURCE_URL}}", safeUrl)
                .replace("{{SALES_COUNT}}", String.valueOf(salesCount))
                .replace("{{USER_COUNT}}", String.valueOf(userCount))
                .replace("{{FRONTEND_URL}}", frontendUrl);
    }

    @GetMapping(value = {"/health", "/api/health"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> health() {
        boolean dbConnected = false;
        String dbVersion = "Supabase PostgreSQL";
        try {
            String rawVersion = jdbcTemplate.queryForObject("SELECT version()", String.class);
            if (rawVersion != null && rawVersion.contains(" ")) {
                String[] parts = rawVersion.split("\\s+");
                if (parts.length >= 2) {
                    dbVersion = parts[0] + " " + parts[1] + " (Supabase)";
                }
            }
            dbConnected = true;
        } catch (Exception ignored) {
        }

        Map<String, Object> status = new LinkedHashMap<>();
        status.put("status", dbConnected ? "UP" : "DEGRADED");
        status.put("timestamp", LocalDateTime.now());
        status.put("database", dbVersion);
        status.put("connected", dbConnected);
        status.put("swagger", "/swagger-ui/index.html");
        status.put("frontend", frontendUrl);
        return ResponseEntity.ok(status);
    }
}
