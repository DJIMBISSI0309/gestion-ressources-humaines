package com.hrm.ecorh.mapper;

import org.mapstruct.*;

import com.hrm.ecorh.dto.request.DemandeCongeRequest;
import com.hrm.ecorh.dto.request.JourFerieRequest;
import com.hrm.ecorh.dto.request.UpdateDemandeCongeRequest;
import com.hrm.ecorh.dto.response.CongeResponse;
import com.hrm.ecorh.dto.response.DemandeCongeResponse;
import com.hrm.ecorh.dto.response.JourFerieResponse;
import com.hrm.ecorh.entities.Conge;
import com.hrm.ecorh.entities.DemandeConge;
import com.hrm.ecorh.entities.JourFerie;

/**
 * Mapper MapStruct pour le module Congés.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface CongeMapper {

    // ── JourFerie ─────────────────────────────────────────────────────────

    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    JourFerie toJourFerieEntity(JourFerieRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateJourFerieFromRequest(JourFerieRequest req,
                                     @MappingTarget JourFerie entity);

    JourFerieResponse toJourFerieResponse(JourFerie entity);

    // ── DemandeConge ──────────────────────────────────────────────────────

    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "employe",        ignore = true)
    @Mapping(target = "responsableRH",  ignore = true)
    @Mapping(target = "nombreJours",    ignore = true)  // calculé par le service
    @Mapping(target = "etatConge",      ignore = true)  // défaut = EN_ATTENTE
    @Mapping(target = "commentaireRH",  ignore = true)
    @Mapping(target = "dateTraitement", ignore = true)
    @Mapping(target = "createdAt",      ignore = true)
    @Mapping(target = "updatedAt",      ignore = true)
    @Mapping(target = "createdBy",      ignore = true)
    @Mapping(target = "updatedBy",      ignore = true)
    DemandeConge toDemandeEntity(DemandeCongeRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "employe",        ignore = true)
    @Mapping(target = "responsableRH",  ignore = true)
    @Mapping(target = "nombreJours",    ignore = true)
    @Mapping(target = "etatConge",      ignore = true)
    @Mapping(target = "commentaireRH",  ignore = true)
    @Mapping(target = "dateTraitement", ignore = true)
    @Mapping(target = "createdAt",      ignore = true)
    @Mapping(target = "updatedAt",      ignore = true)
    @Mapping(target = "createdBy",      ignore = true)
    @Mapping(target = "updatedBy",      ignore = true)
    void updateDemandeFromRequest(UpdateDemandeCongeRequest req,
                                   @MappingTarget DemandeConge entity);

    @Mapping(target = "employeId",
             source = "employe.id")
    @Mapping(target = "employeMatricule",
             source = "employe.matricule")
    @Mapping(target = "employeNomComplet",
             expression = "java(d.getEmploye().getPrenom() + \" \" + d.getEmploye().getNom())")
    @Mapping(target = "responsableRHId",
             source = "responsableRH.id")
    DemandeCongeResponse toDemandeResponse(DemandeConge d);

    // ── Conge ─────────────────────────────────────────────────────────────

    @Mapping(target = "employeId",
             source = "employe.id")
    @Mapping(target = "employeMatricule",
             source = "employe.matricule")
    @Mapping(target = "employeNomComplet",
             expression = "java(c.getEmploye().getPrenom() + \" \" + c.getEmploye().getNom())")
    @Mapping(target = "demandeCongeId",
             source = "demandeConge.id")
    CongeResponse toCongeResponse(Conge c);
}

