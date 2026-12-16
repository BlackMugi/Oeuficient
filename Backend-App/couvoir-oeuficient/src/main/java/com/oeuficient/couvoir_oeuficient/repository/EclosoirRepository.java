package com.oeuficient.couvoir_oeuficient.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oeuficient.couvoir_oeuficient.entity.Eclosoir;

import jakarta.persistence.LockModeType;

public interface EclosoirRepository extends JpaRepository<Eclosoir, Integer> {
    boolean existsByNomEclosoir(String nomEclosoir);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Eclosoir e where e.id = :id")
    Optional<Eclosoir> findByIdForUpdate(@Param("id") Integer id);
}