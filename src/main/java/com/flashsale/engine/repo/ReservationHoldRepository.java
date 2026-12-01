package com.flashsale.engine.repo;

import com.flashsale.engine.domain.HoldStatus;
import com.flashsale.engine.domain.ReservationHold;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservationHoldRepository extends JpaRepository<ReservationHold, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM ReservationHold h WHERE h.id = :id")
    Optional<ReservationHold> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT h FROM ReservationHold h WHERE h.status = :status AND h.expiresAt <= :cutoff")
    List<ReservationHold> findExpiredHolds(@Param("status") HoldStatus status, @Param("cutoff") Instant cutoff);
}