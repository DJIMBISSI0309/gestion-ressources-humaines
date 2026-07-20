 package com.hrm.ecorh.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Candidat;
import com.hrm.ecorh.entities.StatutCandidature;

@Repository
public interface CandidatRepository extends JpaRepository<Candidat, String>,JpaSpecificationExecutor<Candidat> {

    boolean existsByEmail(String email);
    boolean existsByMatricule(String matricule);
    boolean existsByCin(String cin);
    
    Optional<Candidat> findByEmail(String email);
    Optional<Candidat> findByMatricule(String matricule);
    

    Page<Candidat> findByStatut(
            StatutCandidature statut, Pageable pageable);


//Recherche plein texte sur nom, prenom,poste,matricule
    @Query("""
            SELECT c FROM Candidat c 
            WHERE LOWER(c.nom)    LIKE LOWER(CONCAT('%',:q,'%'))
            OR  LOWER(c.prenom)   LIKE LOWER(CONCAT('%',:q,'%'))
            OR LOWER(c.post)      LIKE LOWER(CONCAT('%',:q,'%'))
            OR LOWER(c.matricule) LIKE LOWER(CONCAT('%',:q,'%'))
            """)

    Page<Candidat> searchFullText(@Param("q") String q,Pageable pageable);

    //Charge le candidat avec tous ses rendez vous
    @Query("""
            SELECT DISTINCT c FROM Candidat c
            LEFT JOIN FETCH c.rendezvous rdv
            LEFT JOIN FETCH rdv.ficheEntretien
            WHERE c.id=:id
            """)
    Optional<Candidat> findFullById(@Param("id") String id);        
}
