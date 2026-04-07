package com.tranthai.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String customerName;
    private String phone;
    private String address;

    @Column(columnDefinition = "TEXT")
    private String items;   // JSON string

    private Double total;
    private String payment; // cod | bank
    private String status = "pending"; // pending|confirmed|shipping|done|cancelled
    private String note;

    private LocalDateTime orderDate = LocalDateTime.now();
}
