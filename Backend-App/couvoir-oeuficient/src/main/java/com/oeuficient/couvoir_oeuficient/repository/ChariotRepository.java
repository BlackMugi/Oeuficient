package com.oeuficient.couvoir_oeuficient.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import  java.util.Optional;

import com.oeuficient.couvoir_oeuficient.entity.Chariot;

import jakarta.persistence.LockModeType;

public interface ChariotRepository extends JpaRepository<Chariot, Integer> {
    boolean existsByNomChariot(String nomChariot);
    long countByCouvoirId(Integer couvoirId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Chariot c where c.id = :id")
    Optional<Chariot> findByIdForUpdate(@Param("id") Integer id);
}