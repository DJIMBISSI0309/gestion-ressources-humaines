package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Competence;

import java.util.Optional;

@Repository
public interface CompetenceRepository extends JpaRepository<Competence, String> {

    Page<Competence> findByCarriereId(String carriereId, Pageable pageable);

    boolean existsByCarriereIdAndNomIgnoreCase(String carriereId, String nom);

    Optional<Competence> findByIdAndCarriereId(String id, String carriereId);
}

