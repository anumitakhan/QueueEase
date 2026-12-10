package com.example.smartqueue;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final ServiceOptionRepository services;
    private final QueueTokenRepository tokens;

    public ApiController(ServiceOptionRepository services, QueueTokenRepository tokens) {
        this.services = services; this.tokens = tokens;
    }

    @GetMapping("/services")
    public List<Map<String,Object>> getServices() {
        return services.findAll().stream().map(s -> Map.<String,Object>of("id",s.getId(),"name",s.getName())).toList();
    }

    @PostMapping("/tokens")
    @Transactional
    public Map<String,Object> createToken(@RequestBody Map<String,String> body) {
        String name = body.getOrDefault("customerName", "").trim();
        if (name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your name");
        Long serviceId;
        try { serviceId = Long.valueOf(body.get("serviceId")); }
        catch (Exception e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a service"); }
        ServiceOption service = services.findById(serviceId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
        QueueToken token = new QueueToken();
        token.setCustomerName(name);
        token.setServiceOption(service);
        tokens.save(token);
        token.setTokenNumber("Q" + String.format("%03d", token.getId()));
        tokens.save(token);
        return tokenView(token);
    }

    @GetMapping("/tokens/{id}")
    public Map<String,Object> getToken(@PathVariable Long id) {
        QueueToken token = tokens.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));
       Map<String,Object> result = new HashMap<>(tokenView(token));
        long ahead = tokens.findByServiceOptionIdAndStatusOrderByCreatedAtAsc(token.getServiceOption().getId(), "WAITING")
            .stream().takeWhile(t -> !t.getId().equals(id)).count();
        result.put("peopleAhead", token.getStatus().equals("WAITING") ? ahead : 0);
        result.put("estimatedWaitMinutes", token.getStatus().equals("WAITING") ? ahead * 5 : 0);
        return result;
    }

    @GetMapping("/queue")
    public List<Map<String,Object>> getQueue(@RequestParam Long serviceId) {
        return tokens.findByServiceOptionIdAndStatusOrderByCreatedAtAsc(serviceId, "WAITING")
            .stream().map(this::tokenView).toList();
    }

    @PostMapping("/admin/next")
    @Transactional
    public Map<String,Object> callNext(@RequestParam Long serviceId) {
        QueueToken token = tokens.findFirstByServiceOptionIdAndStatusOrderByCreatedAtAsc(serviceId, "WAITING")
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No waiting customers"));
        token.setStatus("SERVING");
        tokens.save(token);
        return tokenView(token);
    }

    @PostMapping("/admin/{id}/complete")
    @Transactional
    public Map<String,Object> complete(@PathVariable Long id) {
        QueueToken token = tokens.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));
        token.setStatus("COMPLETED");
        token.setCompletedAt(LocalDateTime.now());
        tokens.save(token);
        return tokenView(token);
    }

    @GetMapping("/admin/summary")
    public Map<String,Object> summary() {
        return Map.of("waiting", tokens.countByStatus("WAITING"),
                      "serving", tokens.countByStatus("SERVING"),
                      "completed", tokens.countByStatus("COMPLETED"));
    }

    private Map<String,Object> tokenView(QueueToken t) {
        return Map.of("id",t.getId(),"tokenNumber",t.getTokenNumber(),"customerName",t.getCustomerName(),
          "status",t.getStatus(),"service",t.getServiceOption().getName(),"serviceId",t.getServiceOption().getId(),
          "createdAt",t.getCreatedAt().toString());
    }
}
