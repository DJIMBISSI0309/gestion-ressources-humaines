package com.hrm.ecorh.entities;

public enum StatutDemande {
 EN_ATTENTE,   // soumise, en attente de traitement RH
    APPROUVEE,    // validée → intégrée à la carrière
    REFUSEE,      // rejetée par le RH
    ANNULEE      // annulée par l'employé
}
