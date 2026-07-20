package com.hrm.ecorh.entities;

public enum EtatConge {
    EN_ATTENTE,   // Soumise, en cours d'examen
    APPROUVE,     // Validée par le Responsable RH
    REFUSE,       // Refusée
    ANNULE        // Annulée par l'employé ou le RH
}
