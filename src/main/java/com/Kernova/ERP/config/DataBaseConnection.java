package com.Kernova.ERP.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;

@Configuration

public class DataBaseConnection {
    private static final Logger log = LoggerFactory.getLogger(DataBaseConnection.class);

    @Bean
    public CommandLineRunner verifyDatabaseConnection(DataSource dataSource) {
        return args -> {
            try (Connection connection = dataSource.getConnection()) {
                System.out.println("=================================================");
                System.out.println(" SUCCESS: Database connection established!");
                System.out.println(" Database Product: " + connection.getMetaData().getDatabaseProductName());
                System.out.println(" DB Name: " + connection.getCatalog());
                System.out.println("=================================================");
            } catch (Exception e) {
                System.out.println("=================================================");
                System.out.println(" ERROR: Failed to connect to PostgreSQL!");
                System.out.println(" Details: " + e.getMessage());
                System.out.println("=================================================");
            }
        };
    }
}