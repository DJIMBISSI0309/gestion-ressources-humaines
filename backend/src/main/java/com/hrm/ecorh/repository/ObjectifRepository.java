package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Objectif;
import com.hrm.ecorh.entities.StatutObjectif;

import java.util.Optional;

@Repository
public interface ObjectifRepository extends JpaRepository<Objectif, String> {

    Page<Objectif> findByPlanCarriereId(String planCarriereId, Pageable pageable);

    Page<Objectif> findByPlanCarriereIdAndStatut(String planCarriereId,
                                                  StatutObjectif statut,
                                                  Pageable pageable);

    Optional<Objectif> findByIdAndPlanCarriereId(String id, String planCarriereId);
}
