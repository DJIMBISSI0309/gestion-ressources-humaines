package com.hrm.ecorh.dto.response;

import lombok.*;

/**
 * Solde de congés d'un employé — retourné dans le tableau de bord employé.
 */
@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class SoldeCongeResponse {
    private String employeId;
    private String employeMatricule;
    private String employeNomComplet;
    private String annee;

    private int totalJoursAnnuels;      // droit annuel (ex : 30 jours)
    private int joursDejaUtilises;      // congés approuvés dans l'année
    private int joursEnAttente;         // demandes EN_ATTENTE
    private int joursRestants;          // totalJoursAnnuels - joursDejaUtilises
}
