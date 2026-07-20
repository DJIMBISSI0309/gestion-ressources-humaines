package com.hrm.ecorh.mapper;

import org.mapstruct.*;

import com.hrm.ecorh.dto.request.DemandeCompetenceRequest;
import com.hrm.ecorh.dto.request.DemandeFormationRequest;
import com.hrm.ecorh.dto.request.DemandeMobiliteRequest;
import com.hrm.ecorh.dto.request.UpdateProfilRequest;
import com.hrm.ecorh.dto.response.DemandeCompetenceResponse;
import com.hrm.ecorh.dto.response.DemandeFormationResponse;
import com.hrm.ecorh.dto.response.DemandeMobiliteResponse;
import com.hrm.ecorh.dto.response.ProfilResponse;
import com.hrm.ecorh.entities.DemandeCompetence;
import com.hrm.ecorh.entities.DemandeFormation;
import com.hrm.ecorh.entities.DemandeMobilite;
import com.hrm.ecorh.entities.Employe;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface EmployeModuleMapper {

    // ── Profil Employé ────────────────────────────────────────────────────

    @Mapping(target = "photoUrl", source = "photo")
    ProfilResponse toProfilResponse(Employe employe);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "matricule",     ignore = true)   // immuable
    @Mapping(target = "email",         ignore = true)   // immuable
    @Mapping(target = "role",          ignore = true)   // immuable
    @Mapping(target = "password",      ignore = true)   // géré séparément
    @Mapping(target = "isActive",      ignore = true)
    @Mapping(target = "connecte",      ignore = true)
    @Mapping(target = "post",          ignore = true)   // modifiable par RH seulement
    @Mapping(target = "photo",         ignore = true)   // upload séparé
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "updatedAt",     ignore = true)
    @Mapping(target = "createdBy",     ignore = true)
    @Mapping(target = "updatedBy",     ignore = true)
    void updateProfilFromRequest(UpdateProfilRequest req,
                                  @MappingTarget Employe employe);

    // ── DemandeFormation ──────────────────────────────────────────────────

    @Mapping(target = "id",                       ignore = true)
    @Mapping(target = "employeId",                ignore = true)
    @Mapping(target = "statut",                   ignore = true)
    @Mapping(target = "commentaireRH",            ignore = true)
    @Mapping(target = "traitePar",                ignore = true)
    @Mapping(target = "dateTraitement",           ignore = true)
    @Mapping(target = "besoinFormationCarriereId", ignore = true)
    @Mapping(target = "createdAt",                ignore = true)
    @Mapping(target = "updatedAt",                ignore = true)
    @Mapping(target = "createdBy",                ignore = true)
    @Mapping(target = "updatedBy",                ignore = true)
    DemandeFormation toFormationEntity(DemandeFormationRequest req);

    @Mapping(target = "employeNomComplet", ignore = true) // enrichi par le service
    DemandeFormationResponse toFormationResponse(DemandeFormation entity);

    // ── DemandeMobilite ───────────────────────────────────────────────────

    @Mapping(target = "id",                  ignore = true)
    @Mapping(target = "employeId",           ignore = true)
    @Mapping(target = "statut",              ignore = true)
    @Mapping(target = "commentaireRH",       ignore = true)
    @Mapping(target = "traitePar",           ignore = true)
    @Mapping(target = "dateTraitement",      ignore = true)
    @Mapping(target = "mobiliteCarriereId",  ignore = true)
    @Mapping(target = "createdAt",           ignore = true)
    @Mapping(target = "updatedAt",           ignore = true)
    @Mapping(target = "createdBy",           ignore = true)
    @Mapping(target = "updatedBy",           ignore = true)
    DemandeMobilite toMobiliteEntity(DemandeMobiliteRequest req);

    @Mapping(target = "employeNomComplet", ignore = true)
    DemandeMobiliteResponse toMobiliteResponse(DemandeMobilite entity);

    // ── DemandeCompetence ─────────────────────────────────────────────────

    @Mapping(target = "id",                    ignore = true)
    @Mapping(target = "employeId",             ignore = true)
    @Mapping(target = "statut",                ignore = true)
    @Mapping(target = "commentaireRH",         ignore = true)
    @Mapping(target = "traitePar",             ignore = true)
    @Mapping(target = "dateTraitement",        ignore = true)
    @Mapping(target = "competenceCarriereId",  ignore = true)
    @Mapping(target = "createdAt",             ignore = true)
    @Mapping(target = "updatedAt",             ignore = true)
    @Mapping(target = "createdBy",             ignore = true)
    @Mapping(target = "updatedBy",             ignore = true)
    DemandeCompetence toCompetenceEntity(DemandeCompetenceRequest req);

    @Mapping(target = "employeNomComplet", ignore = true)
    DemandeCompetenceResponse toCompetenceResponse(DemandeCompetence entity);
}
