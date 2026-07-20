package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.BesoinFormation;
import com.hrm.ecorh.entities.StatutBesoin;

import java.util.Optional;

@Repository
public interface BesoinFormationRepository extends JpaRepository<BesoinFormation, String> {

    Page<BesoinFormation> findByCarriereId(String carriereId, Pageable pageable);

    Page<BesoinFormation> findByCarriereIdAndStatut(String carriereId,
                                                     StatutBesoin statut,
                                                     Pageable pageable);

    Optional<BesoinFormation> findByIdAndCarriereId(String id, String carriereId);
}
