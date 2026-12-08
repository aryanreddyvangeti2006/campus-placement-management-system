package com.campus.placement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Campus Placement Management System.
 * @SpringBootApplication enables component scanning, auto-configuration, and configuration properties.
 */
@SpringBootApplication
public class CampusPlacementApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusPlacementApplication.class, args);
    }
}
