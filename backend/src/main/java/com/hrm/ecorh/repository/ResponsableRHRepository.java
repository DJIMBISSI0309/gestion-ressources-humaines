package com.hrm.ecorh.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrm.ecorh.entities.ResponsableRH;

@Repository
public interface ResponsableRHRepository extends JpaRepository<ResponsableRH, String> {

    Page<ResponsableRH> findByIsActive(Boolean isActive, Pageable pageable);
    
    Optional<ResponsableRH> findByEmail(String email);

    boolean existsByEmail(String email);
}
