package com.axlero.dashboardbuilder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class DashboardBuilderApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardBuilderApplication.class, args);
    }
}
