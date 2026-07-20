 package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Conge;
import com.hrm.ecorh.entities.TypeConge;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CongeRepository extends JpaRepository<Conge, String> {

    Page<Conge> findByEmployeId(String employeId, Pageable pageable);

    Page<Conge> findByEmployeIdAndTypeConge(
            String employeId, TypeConge type, Pageable pageable);

    /** Congés actifs chevauchant une période */
    @Query("""
           SELECT c FROM Conge c
           WHERE c.employe.id = :employeId
             AND c.isActive   = true
             AND c.dateDebut  <= :dateFin
             AND c.dateFin    >= :dateDebut
           """)
    List<Conge> findActiveOverlapping(@Param("employeId") String employeId,
                                      @Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin")   LocalDate dateFin);

    /** Total jours consommés par type dans l'année */
    @Query("""
           SELECT COALESCE(SUM(c.nombreJours), 0) FROM Conge c
           WHERE c.employe.id  = :employeId
             AND c.isActive    = true
             AND YEAR(c.dateDebut) = :annee
           """)
    int sumJoursParAnnee(@Param("employeId") String employeId,
                         @Param("annee")     int annee);
}

