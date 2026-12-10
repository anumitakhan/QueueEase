package com.example.smartqueue;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface QueueTokenRepository extends JpaRepository<QueueToken, Long> {
    List<QueueToken> findByServiceOptionIdAndStatusOrderByCreatedAtAsc(Long serviceId, String status);
    long countByServiceOptionIdAndStatus(Long serviceId, String status);
    Optional<QueueToken> findFirstByServiceOptionIdAndStatusOrderByCreatedAtAsc(Long serviceId, String status);
    long countByStatus(String status);
}
