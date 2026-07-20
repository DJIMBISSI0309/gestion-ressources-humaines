package com.hrm.ecorh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Carriere;

import java.util.Optional;

@Repository
public interface CarriereRepository extends JpaRepository<Carriere, String> {

    Optional<Carriere> findByEmployeId(String employeId);

    boolean existsByEmployeId(String employeId);

    @Query("""
           SELECT c FROM Carriere c
           LEFT JOIN FETCH c.posteActuel
           LEFT JOIN FETCH c.planCarriere pc
           LEFT JOIN FETCH pc.objectifs
           LEFT JOIN FETCH pc.cheminProgression
           WHERE c.employe.id = :employeId
           """)
    Optional<Carriere> findFullByEmployeId(@Param("employeId") String employeId);
}
