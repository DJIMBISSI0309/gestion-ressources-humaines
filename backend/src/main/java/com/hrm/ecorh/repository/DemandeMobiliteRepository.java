package com.hrm.ecorh.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.DemandeMobilite;
import com.hrm.ecorh.entities.StatutDemande;

@Repository
public interface DemandeMobiliteRepository
        extends JpaRepository<DemandeMobilite, String> {

    Page<DemandeMobilite> findByEmployeId(String employeId, Pageable pageable);

    Page<DemandeMobilite> findByEmployeIdAndStatut(
            String employeId, StatutDemande statut, Pageable pageable);

    Page<DemandeMobilite> findByStatut(StatutDemande statut, Pageable pageable);

    Optional<DemandeMobilite> findByIdAndEmployeId(String id, String employeId);

    /** Vérifie s'il existe déjà une demande EN_ATTENTE pour le même nouveau poste */
    boolean existsByEmployeIdAndNouveauPosteIgnoreCaseAndStatut(
            String employeId, String nouveauPoste, StatutDemande statut);

}
