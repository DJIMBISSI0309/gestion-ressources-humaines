package com.hrm.ecorh.dto.request;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class EmployeSearchRequest {

    private String nom;
    private String prenom;
    private String matricule;
    private String post;
    private String cin;
    private Boolean isActive;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissanceFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissanceTo;

    // Pagination
    private int page = 0;
    private int size = 10;
    private String sortBy = "nom";
    private String sortDir = "asc";
}
