package com.flashsale.engine.repo;

import com.flashsale.engine.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByHoldId(Long holdId);

    List<Booking> findByUserId(String userId);

    boolean existsByHoldId(Long holdId);
}