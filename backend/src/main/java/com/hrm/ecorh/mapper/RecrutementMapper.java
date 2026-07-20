package com.hrm.ecorh.mapper;

import org.mapstruct.*;

import com.hrm.ecorh.dto.request.CandidatRequest;
import com.hrm.ecorh.dto.request.FicheEntretienRequest;
import com.hrm.ecorh.dto.request.RendezVousRequest;
import com.hrm.ecorh.dto.request.UpdateCandidatRequest;
import com.hrm.ecorh.dto.request.UpdateRendezVousRequest;
import com.hrm.ecorh.dto.response.CandidatResponse;
import com.hrm.ecorh.dto.response.CandidatSummaryResponse;
import com.hrm.ecorh.dto.response.FicheEntretienResponse;
import com.hrm.ecorh.dto.response.RendezVousResponse;
import com.hrm.ecorh.entities.Candidat;
import com.hrm.ecorh.entities.FicheEntretien;
import com.hrm.ecorh.entities.RendezVous;

/**
 * Mapper MapStruct pour le module Recrutement.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface RecrutementMapper {

    // ── Candidat ──────────────────────────────────────────────────────────

    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "statut",     ignore = true)   // défaut = SOUMISE
    @Mapping(target = "rendezvous", ignore = true)
    @Mapping(target = "cv",         ignore = true)   // géré par FileStorageService
    @Mapping(target = "lettreMotivation", ignore = true)
    @Mapping(target = "diplome",    ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    @Mapping(target = "createdBy",  ignore = true)
    @Mapping(target = "updatedBy",  ignore = true)
    Candidat toEntity(CandidatRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "matricule",  ignore = true)   // matricule immuable
    @Mapping(target = "rendezvous", ignore = true)
    @Mapping(target = "cv",         ignore = true)
    @Mapping(target = "lettreMotivation", ignore = true)
    @Mapping(target = "diplome",    ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    @Mapping(target = "createdBy",  ignore = true)
    @Mapping(target = "updatedBy",  ignore = true)

    void updateCandidatFromRequest(UpdateCandidatRequest req,
                                    @MappingTarget Candidat candidat);

    @Mapping(target = "cvUrl",               source = "cv")
    @Mapping(target = "lettreMotivationUrl", source = "lettreMotivation")
    @Mapping(target = "diplomeUrl",          source = "diplome")

    CandidatResponse toCandidatResponse(Candidat candidat);

    
    @Mapping(target = "hasCv",               expression = "java(candidat.getCv() != null)")
    @Mapping(target = "hasLettreMotivation", expression = "java(candidat.getLettreMotivation() != null)")
    @Mapping(target = "hasDiplome",          expression = "java(candidat.getDiplome() != null)")
    @Mapping(target = "nbEntretiens",        expression = "java(candidat.getRendezvous().size())")
    
    CandidatSummaryResponse toCandidatSummary(Candidat candidat);

    // ── RendezVous ────────────────────────────────────────────────────────

    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "candidat",        ignore = true)
    @Mapping(target = "ficheEntretien",  ignore = true)
    @Mapping(target = "isActive",        ignore = true)
    @Mapping(target = "createdAt",       ignore = true)
    @Mapping(target = "updatedAt",       ignore = true)
    @Mapping(target = "createdBy",       ignore = true)
    @Mapping(target = "updatedBy",       ignore = true)
    RendezVous toRendezVousEntity(RendezVousRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "candidat",       ignore = true)
    @Mapping(target = "ficheEntretien", ignore = true)
    @Mapping(target = "isActive",       ignore = true)
    @Mapping(target = "createdAt",      ignore = true)
    @Mapping(target = "updatedAt",      ignore = true)
    @Mapping(target = "createdBy",      ignore = true)
    @Mapping(target = "updatedBy",      ignore = true)
    void updateRendezVousFromRequest(UpdateRendezVousRequest req,
                                     @MappingTarget RendezVous rdv);

    @Mapping(target = "candidatId",
             source = "candidat.id")
    @Mapping(target = "candidatNomComplet",
             expression = "java(rdv.getCandidat().getPrenom() + \" \" + rdv.getCandidat().getNom())")
    RendezVousResponse toRendezVousResponse(RendezVous rdv);

    // ── FicheEntretien ────────────────────────────────────────────────────

    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    FicheEntretien toFicheEntity(FicheEntretienRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateFicheFromRequest(FicheEntretienRequest req,
                                 @MappingTarget FicheEntretien fiche);

    FicheEntretienResponse toFicheResponse(FicheEntretien fiche);
}
