package com.hrm.ecorh.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String nom;

    private String prenom;

    private String telephone;

    private String adresse;

    private String photo;

    private String password;
}
