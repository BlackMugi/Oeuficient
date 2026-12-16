package com.oeuficient.couvoir_oeuficient.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oeuficient.couvoir_oeuficient.entity.Eclosion;

import jakarta.persistence.LockModeType;

public interface EclosionRepository extends JpaRepository<Eclosion, Integer> {
    boolean existsByIncubationId(Integer incubationId);

    /** Éclosion non collectée (ni date de collecte, ni nombre de poussins) dans cet éclosoir. */
    boolean existsByEclosoirIdAndDateCollecteIsNullAndNombrePoussinIsNull(Integer eclosoirId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Eclosion e where e.id = :id")
    Optional<Eclosion> findByIdForUpdate(@Param("id") Integer id);
}