package com.hrm.ecorh.repository;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.RendezVous;
import com.hrm.ecorh.entities.StatutRendezVous;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, String> {
   
    Page<RendezVous> findByCandidatId(String candidatId,Pageable pageable);
    Optional<RendezVous> findByIdAndCandidatId(String id,String caindidatId);
    Page<RendezVous> findByStatut(StatutRendezVous statut,Pageable pageable);
    
    //Entretien du jour
    List<RendezVous> findByDateAndIsActiveTrue(LocalDate date);
    
    //Verifier Conflict horaire
    @Query("""
            SELECT COUNT(r) >0 FROM RendezVous r
            WHERE r.date=:date
            AND r.heure=:heure
            AND r.statut NOT IN ('ANNULE','REALISE')
            AND r.id !=:excludeId
            """)
            boolean existsConflict(@Param("date") LocalDate date ,
                                  @Param("heure") java.time.LocalTime heure,
                                  @Param ("excludeId") String excludeId);
    //Planning par periode
    @Query("""
            SELECT r FROM RendezVous r
            WHERE r.date BETWEEN :from AND :to
            AND r.isActive=true
            ORDER BY r.date ASC ,r.heure ASC
            """)
    List<RendezVous>findPlanning(@Param("from")LocalDate from,
                                 @Param("to") LocalDate to) ;       

}
