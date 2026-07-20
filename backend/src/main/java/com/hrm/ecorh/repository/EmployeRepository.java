package com.hrm.ecorh.repository;

import com.hrm.ecorh.entities.Employe;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, String>,
        JpaSpecificationExecutor<Employe> {

    Optional<Employe> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    boolean existsByCin(String cin);

    /**
     * Recherche plein-texte basique sur nom, prénom ou matricule.
     */
    @Query("""
        SELECT e FROM Employe e
        WHERE LOWER(e.nom)       LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(e.prenom)    LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(e.matricule) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(e.post)      LIKE LOWER(CONCAT('%', :q, '%'))
        """)
    Page<Employe> searchFullText(@Param("q") String query, Pageable pageable);

    Page<Employe> findByIsActive(Boolean isActive, Pageable pageable);
}