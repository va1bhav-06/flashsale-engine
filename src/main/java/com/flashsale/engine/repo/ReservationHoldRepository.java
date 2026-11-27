package com.flashsale.engine.repo;

import com.flashsale.engine.domain.ReservationHold;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationHoldRepository extends JpaRepository<ReservationHold, Long> {
}