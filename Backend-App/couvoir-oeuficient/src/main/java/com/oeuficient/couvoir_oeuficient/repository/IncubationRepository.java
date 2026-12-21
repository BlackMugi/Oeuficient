package com.oeuficient.couvoir_oeuficient.repository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oeuficient.couvoir_oeuficient.entity.Incubation;

import jakarta.persistence.LockModeType;

public interface IncubationRepository extends JpaRepository<Incubation, Integer> {

    Optional<Incubation> findFirstByLotIdOrderByDateFinIncubationDesc(Integer lotId);

    // Incubation active = incubation du chariot qui n'a pas encore d'éclosion
    @Query("""
            select count(i) from Incubation i
            where i.chariot.id = :chariotId
              and not exists (select e.id from Eclosion e where e.incubation = i)
            """)
    long countActivesByChariotId(@Param("chariotId") Integer chariotId);

    // Chariots occupés (une seule requête pour la liste, pas de N+1)
    @Query("""
            select distinct i.chariot.id from Incubation i
            where not exists (select e.id from Eclosion e where e.incubation = i)
            """)
    Set<Integer> findIdsChariotsOccupes();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Incubation i where i.id = :id")
    Optional<Incubation> findByIdForUpdate(@Param("id") Integer id);
}