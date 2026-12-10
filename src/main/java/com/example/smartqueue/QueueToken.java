package com.example.smartqueue;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "queue_tokens")
public class QueueToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String tokenNumber;
    private String customerName;
    private String status = "WAITING";
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime completedAt;

    @ManyToOne(optional = false)
    private ServiceOption serviceOption;

    public Long getId() { return id; }
    public String getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(String tokenNumber) { this.tokenNumber = tokenNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public ServiceOption getServiceOption() { return serviceOption; }
    public void setServiceOption(ServiceOption serviceOption) { this.serviceOption = serviceOption; }
}
