package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.DemandeConge;
import com.hrm.ecorh.entities.EtatConge;

import java.time.LocalDate;
// import java.util.List;
import java.util.Optional;

@Repository
public interface DemandeCongeRepository
        extends JpaRepository<DemandeConge, String>,
                JpaSpecificationExecutor<DemandeConge> {

    // Par employé
    Page<DemandeConge> findByEmployeId(String employeId, Pageable pageable);

    Page<DemandeConge> findByEmployeIdAndEtatConge(
            String employeId, EtatConge etat, Pageable pageable);

    // Par état global
    Page<DemandeConge> findByEtatConge(EtatConge etat, Pageable pageable);

    Optional<DemandeConge> findByIdAndEmployeId(String id, String employeId);

    /** Détection de chevauchement de dates pour un employé */
    @Query("""
           SELECT COUNT(d) > 0 FROM DemandeConge d
           WHERE d.employe.id = :employeId
             AND d.etatConge  NOT IN ('REFUSE','ANNULE')
             AND d.dateDebut  <= :dateFin
             AND d.dateFin    >= :dateDebut
             AND d.id        != :excludeId
           """)
    boolean existsChevauchement(@Param("employeId")  String employeId,
                                @Param("dateDebut")  LocalDate dateDebut,
                                @Param("dateFin")    LocalDate dateFin,
                                @Param("excludeId")  String excludeId);

    /** Jours déjà consommés dans l'année par un employé (congés approuvés) */
    @Query("""
           SELECT COALESCE(SUM(d.nombreJours), 0) FROM DemandeConge d
           WHERE d.employe.id = :employeId
             AND d.etatConge  = 'APPROUVE'
             AND YEAR(d.dateDebut) = :annee
           """)
    int sumJoursApprouves(@Param("employeId") String employeId,
                          @Param("annee")     int annee);

    /** Jours en attente pour un employé */
    @Query("""
           SELECT COALESCE(SUM(d.nombreJours), 0) FROM DemandeConge d
           WHERE d.employe.id = :employeId
             AND d.etatConge  = 'EN_ATTENTE'
           """)
    int sumJoursEnAttente(@Param("employeId") String employeId);

    /** Demandes en attente à traiter (tableau de bord RH) */
    Page<DemandeConge> findByEtatCongeOrderByCreatedAtAsc(
            EtatConge etat, Pageable pageable);
}

