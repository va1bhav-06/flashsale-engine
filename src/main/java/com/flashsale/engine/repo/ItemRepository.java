package com.flashsale.engine.repo;

import com.flashsale.engine.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @Modifying
    @Query("""
        UPDATE Item i
        SET i.availableQuantity = i.availableQuantity - :qty
        WHERE i.id = :itemId AND i.availableQuantity >= :qty
        """)
    int decrementAvailableIfEnough(@Param("itemId") Long itemId, @Param("qty") int qty);
}