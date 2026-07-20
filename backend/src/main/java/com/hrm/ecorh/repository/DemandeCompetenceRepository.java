package com.hrm.ecorh.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.DemandeCompetence;
import com.hrm.ecorh.entities.StatutDemande;

@Repository
public interface DemandeCompetenceRepository
        extends JpaRepository<DemandeCompetence, String> {

    Page<DemandeCompetence> findByEmployeId(String employeId, Pageable pageable);

    Page<DemandeCompetence> findByEmployeIdAndStatut(
            String employeId, StatutDemande statut, Pageable pageable);

    Page<DemandeCompetence> findByStatut(StatutDemande statut, Pageable pageable);

    Optional<DemandeCompetence> findByIdAndEmployeId(String id, String employeId);

    /** Vérifie doublon compétence EN_ATTENTE (même nom, même employé) */
    boolean existsByEmployeIdAndNomIgnoreCaseAndStatut(
            String employeId, String nom, StatutDemande statut);

}
