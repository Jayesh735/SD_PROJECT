package com.cinematix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 *  ██████╗██╗███╗   ██╗███████╗███╗   ███╗ █████╗ ████████╗██╗██╗  ██╗
 * ██╔════╝██║████╗  ██║██╔════╝████╗ ████║██╔══██╗╚══██╔══╝██║╚██╗██╔╝
 * ██║     ██║██╔██╗ ██║█████╗  ██╔████╔██║███████║   ██║   ██║ ╚███╔╝
 * ██║     ██║██║╚██╗██║██╔══╝  ██║╚██╔╝██║██╔══██║   ██║   ██║ ██╔██╗
 * ╚██████╗██║██║ ╚████║███████╗██║ ╚═╝ ██║██║  ██║   ██║   ██║██╔╝ ██╗
 *  ╚═════╝╚═╝╚═╝  ╚═══╝╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝   ╚═╝   ╚═╝╚═╝  ╚═╝
 *
 * Online Movie Ticket Booking System
 * Built with Spring Boot 3, H2 Database, Strategy + Observer + Factory Patterns
 *
 * @EnableScheduling — enables the seat-lock expiry scheduler
 */
@SpringBootApplication
@EnableScheduling
public class CineMatixApplication {
    public static void main(String[] args) {
        SpringApplication.run(CineMatixApplication.class, args);
    }
}
