package com.axlero.dashboardbuilder.config;

import com.axlero.dashboardbuilder.entities.SalesData;
import com.axlero.dashboardbuilder.repositories.SalesDataRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initSalesData(SalesDataRepository salesDataRepository) {
        return args -> {
            if (salesDataRepository.count() == 0) {
                salesDataRepository.saveAll(List.of(
                        new SalesData("North", "Electronics", 12500.0, 45, LocalDate.now().minusDays(10)),
                        new SalesData("North", "Apparel", 8300.0, 120, LocalDate.now().minusDays(8)),
                        new SalesData("North", "Furniture", 15400.0, 22, LocalDate.now().minusDays(6)),
                        new SalesData("South", "Electronics", 18200.0, 60, LocalDate.now().minusDays(9)),
                        new SalesData("South", "Apparel", 9100.0, 135, LocalDate.now().minusDays(7)),
                        new SalesData("South", "Furniture", 11000.0, 18, LocalDate.now().minusDays(5)),
                        new SalesData("East", "Electronics", 22000.0, 75, LocalDate.now().minusDays(11)),
                        new SalesData("East", "Apparel", 14500.0, 190, LocalDate.now().minusDays(4)),
                        new SalesData("East", "Furniture", 8900.0, 15, LocalDate.now().minusDays(3)),
                        new SalesData("West", "Electronics", 19800.0, 68, LocalDate.now().minusDays(12)),
                        new SalesData("West", "Apparel", 11200.0, 140, LocalDate.now().minusDays(2)),
                        new SalesData("West", "Furniture", 13400.0, 25, LocalDate.now().minusDays(1))
                ));
            }
        };
    }
}

