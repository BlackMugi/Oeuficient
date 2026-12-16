package com.oeuficient.couvoir_oeuficient.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oeuficient.couvoir_oeuficient.entity.Incubation;

public interface IncubationRepository extends JpaRepository<Incubation, Integer> {
    Optional<Incubation> findFirstByLotIdOrderByDateFinIncubationDesc(Integer lotId);
        // Incubation active = incubation du chariot qui n'a pas encore d'éclosion
    @Query("""
            select count(i) from Incubation i
            where i.chariot.id = :chariotId
              and not exists (select e.id from Eclosion e where e.incubation = i)
            """)
    long countActivesByChariotId(@Param("chariotId") Integer chariotId);
}