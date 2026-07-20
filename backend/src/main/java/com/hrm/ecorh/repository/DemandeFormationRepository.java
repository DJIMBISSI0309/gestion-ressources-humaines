package com.hrm.ecorh.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.DemandeFormation;
import com.hrm.ecorh.entities.StatutDemande;

@Repository
public interface DemandeFormationRepository
        extends JpaRepository<DemandeFormation, String> {

    Page<DemandeFormation> findByEmployeId(String employeId, Pageable pageable);

    Page<DemandeFormation> findByEmployeIdAndStatut(
            String employeId, StatutDemande statut, Pageable pageable);

    Page<DemandeFormation> findByStatut(StatutDemande statut, Pageable pageable);

    Optional<DemandeFormation> findByIdAndEmployeId(String id, String employeId);

    long countByEmployeIdAndStatut(String employeId, StatutDemande statut);
}
