package com.hrm.ecorh.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hrm.ecorh.entities.Role;

import lombok.*;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class ProfilResponse {
    private String    id;
    private String    matricule;
    private String    nom;
    private String    prenom;
    private String    email;
    private String    cin;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;
    private String    adresse;
    private String    telephone;
    private String    post;
    private String    photoUrl;
    private Role      role;
    private Boolean   isActive;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private String    updatedBy;

}
