package com.hrm.ecorh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.Mobilite;

import java.util.Optional;

@Repository
public interface MobiliteRepository extends JpaRepository<Mobilite, String> {

    Page<Mobilite> findByCarriereIdOrderByDateDesc(String carriereId, Pageable pageable);

    Optional<Mobilite> findByIdAndCarriereId(String id, String carriereId);
}

