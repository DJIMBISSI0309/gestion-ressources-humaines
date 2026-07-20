 package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.JourFerie;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JourFerieRepository extends JpaRepository<JourFerie, String> {

    List<JourFerie> findByAnneeOrderByDateAsc(String annee);

    boolean existsByDateAndLibelle(LocalDate date, String libelle);

    Page<JourFerie> findByAnnee(String annee, Pageable pageable);

    /** Jours fériés dans une période (pour calcul nombre de jours ouvrés) */
    List<JourFerie> findByDateBetween(LocalDate debut, LocalDate fin);

    long countByAnnee(String annee);
}

