package com.oeuficient.couvoir_oeuficient.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import com.oeuficient.couvoir_oeuficient.entity.Lot;

import jakarta.persistence.LockModeType;

public interface LotRepository extends JpaRepository <Lot, Integer> {
    Boolean existsByNumLot(Integer numLot);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Lot l where l.id = :id")
    Optional<Lot> findByIdForUpdate(@Param("id") Integer id);
}
