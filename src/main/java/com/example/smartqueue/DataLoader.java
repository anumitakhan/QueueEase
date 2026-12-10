package com.example.smartqueue;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final ServiceOptionRepository repository;
    public DataLoader(ServiceOptionRepository repository) { this.repository = repository; }
    @Override public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new ServiceOption("General Enquiry"));
            repository.save(new ServiceOption("Fee Payment"));
            repository.save(new ServiceOption("Document Verification"));
            repository.save(new ServiceOption("Customer Support"));
        }
    }
}
