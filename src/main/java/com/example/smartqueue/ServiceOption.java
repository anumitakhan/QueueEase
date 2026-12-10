package com.example.smartqueue;

import jakarta.persistence.*;

@Entity
public class ServiceOption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    public ServiceOption() {}
    public ServiceOption(String name) { this.name = name; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
