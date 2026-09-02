package com.ticketsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * EN: Entry point of the Multi-Tenant Support Ticket Management System backend.
 * TR: Çok Kiracılı (Multi-Tenant) Destek Ticket Yönetim Sistemi backend'inin giriş noktası.
 */
@SpringBootApplication
public class TicketSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketSystemApplication.class, args);
    }
}
