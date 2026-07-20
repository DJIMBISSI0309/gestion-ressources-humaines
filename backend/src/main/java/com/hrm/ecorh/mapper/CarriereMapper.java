package com.hrm.ecorh.mapper;
import org.mapstruct.*;
// import org.springframework.context.annotation.Bean;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CheminProgressionRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.ObjectifRequest;
import com.hrm.ecorh.dto.request.PosteActuelRequest;
import com.hrm.ecorh.dto.response.BesoinFormationResponse;
import com.hrm.ecorh.dto.response.CarriereResponse;
import com.hrm.ecorh.dto.response.CheminProgressionResponse;
import com.hrm.ecorh.dto.response.CompetenceResponse;
import com.hrm.ecorh.dto.response.MobiliteResponse;
import com.hrm.ecorh.dto.response.ObjectifResponse;
import com.hrm.ecorh.dto.response.PlanCarriereResponse;
import com.hrm.ecorh.dto.response.PosteActuelResponse;
import com.hrm.ecorh.entities.BesoinFormation;
import com.hrm.ecorh.entities.Carriere;
import com.hrm.ecorh.entities.CheminProgression;
import com.hrm.ecorh.entities.Competence;
import com.hrm.ecorh.entities.Mobilite;
import com.hrm.ecorh.entities.Objectif;
import com.hrm.ecorh.entities.PlanCarriere;
import com.hrm.ecorh.entities.PosteActuel;

/**
 * Mapper MapStruct pour le module Carrière.
 *
 * <p>Toutes les méthodes {@code updateXxx} utilisent {@link NullValuePropertyMappingStrategy#IGNORE}
 * pour ne modifier que les champs effectivement renseignés dans la requête.
 */
  @Mapper(componentModel = "spring", 
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)

public interface CarriereMapper {

    //Carriere
    @Mapping(target = "employeId", source = "employe.id")
    @Mapping(target = "employeNomComplet", 
    expression = "java(carriere.getEmploye().getPrenom() + \" \" + carriere.getEmploye().getNom())")
    CarriereResponse toCarriereResponse(Carriere carriere);

    //PosteActuel
    PosteActuelResponse toPosteActuelResponse(PosteActuel poste);
    PosteActuel toPosteEntity(PosteActuelRequest req);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updatePosteFromRequest(PosteActuelRequest req, @MappingTarget PosteActuel entity);

    //Competence
    CompetenceResponse toCompetenceResponse(Competence competence);
    
    @Mapping(target = "id", ignore = true)  // ID généré par la base, ne pas mapper depuis la requête
    @Mapping(target = "carriere", ignore = true) // Géré séparément, ne pas mapper depuis la requête
    @Mapping(target = "createdAt", ignore = true) // Géré par JPA, ne pas mapper depuis la requête
    @Mapping(target = "updatedAt", ignore = true) // Géré par JPA, ne pas mapper depuis la requête
    Competence toCompetenceEntity(CompetenceRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target="id",ignore=true)
    @Mapping(target = "carriere", ignore = true)
    void updateCompetenceFromRequest(CompetenceRequest req, @MappingTarget Competence copetence);

    
    //Besion formation
    BesoinFormationResponse toBesoinResponse(BesoinFormation besion);
    
    @Mapping(target = "id", ignore = true)  
    @Mapping(target = "carriere", ignore = true) 
    @Mapping(target = "createdAt", ignore = true) 
    @Mapping(target = "updatedAt", ignore = true) 
    BesoinFormation toBesoinEntity(BesoinFormationRequest req);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target="id",ignore=true)
    @Mapping(target = "carriere", ignore = true)
    void updateBesoinFromRequest(BesoinFormationRequest req, @MappingTarget BesoinFormation besoin);

    //Mobilite
    MobiliteResponse toMobiliteResponse(Mobilite mobilite);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carriere", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)

    Mobilite toMobiliteEntity(MobiliteRequest req);

   //Objectif
   ObjectifResponse toObjectifResponse(Objectif objectif);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "planCarriere", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Objectif toObjectifEntity(ObjectifRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target="id",ignore=true)
    @Mapping(target = "planCarriere", ignore = true)
    void updateObjectifFromRequest(ObjectifRequest req, @MappingTarget Objectif objectif);

    //chemin de progression
    CheminProgressionResponse toCheminResponse(CheminProgression chemin);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CheminProgression toCheminEntity(CheminProgressionRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target="id",ignore=true)  
    void updateCheminFromRequest(CheminProgressionRequest req, @MappingTarget CheminProgression chemin);

    //Plan de carriere

    PlanCarriereResponse toPlanCarriereResponse(PlanCarriere plan);

}
