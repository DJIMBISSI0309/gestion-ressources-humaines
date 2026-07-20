package com.hrm.ecorh.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.ObjectifRequest;
import com.hrm.ecorh.dto.request.UpdateCarriereRequest;
import com.hrm.ecorh.dto.response.BesoinFormationResponse;
import com.hrm.ecorh.dto.response.CarriereResponse;
import com.hrm.ecorh.dto.response.CompetenceResponse;
import com.hrm.ecorh.dto.response.MobiliteResponse;
import com.hrm.ecorh.dto.response.ObjectifResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.BesoinFormation;
import com.hrm.ecorh.entities.Carriere;
import com.hrm.ecorh.entities.CheminProgression;
import com.hrm.ecorh.entities.Competence;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.Mobilite;
import com.hrm.ecorh.entities.Objectif;
import com.hrm.ecorh.entities.PlanCarriere;
import com.hrm.ecorh.entities.PosteActuel;
import com.hrm.ecorh.entities.StatutBesoin;
import com.hrm.ecorh.entities.StatutObjectif;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.CarriereMapper;
import com.hrm.ecorh.repository.BesoinFormationRepository;
import com.hrm.ecorh.repository.CarriereRepository;
import com.hrm.ecorh.repository.CompetenceRepository;
import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.repository.MobiliteRepository;
import com.hrm.ecorh.repository.ObjectifRepository;
import com.hrm.ecorh.service.AuditLogService;
import com.hrm.ecorh.service.CarriereService;



@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class CarriereServiceImpl implements CarriereService{

    private final CarriereRepository      carriereRepository;
    private final CompetenceRepository    competenceRepository;
    private final BesoinFormationRepository besoinRepository;
    private final MobiliteRepository      mobiliteRepository;
    private final ObjectifRepository      objectifRepository;
    private final EmployeRepository       employeRepository;

    private final CarriereMapper  carriereMapper;
    private final AuditLogService auditLogService;

    
    //  INITIALISATION — créer la carrière d'un employé (si inexistante)
    

    /**
     * Initialise une carrière vide pour un employé.
     * Appelé automatiquement si la carrière n'existe pas encore.
     */
     @Override
    public CarriereResponse initCarriere(String employeId,
                                          String performedBy,
                                          HttpServletRequest httpReq) {
        if (carriereRepository.existsByEmployeId(employeId)) {
            throw new ConflictException(
                    "Une carrière existe déjà pour l'employé : " + employeId);
        }

        Employe employe = findEmploye(employeId);

        Carriere carriere = Carriere.builder()
                .employe(employe)
                .build();

        Carriere saved = carriereRepository.save(carriere);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Carriere", saved.getId(),
                "Initialisation carrière pour employé : " + employe.getMatricule(), httpReq);

        log.info("Carrière initialisée pour {} par {}", employe.getMatricule(), performedBy);
        return carriereMapper.toCarriereResponse(saved);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-1 : Ajouter une compétence
    // ══════════════════════════════════════════════════════════════════════
    @Override
    public CompetenceResponse addCompetence(String employeId,
                                             CompetenceRequest req,
                                             String performedBy,
                                             HttpServletRequest httpReq) {
        Carriere carriere = getOrInitCarriere(employeId, performedBy, httpReq);

        // Vérification doublon (même nom, même carrière)
        if (competenceRepository.existsByCarriereIdAndNomIgnoreCase(
                carriere.getId(), req.getNom())) {
            throw new ConflictException(
                    "La compétence \"" + req.getNom() + "\" existe déjà pour cet employé");
        }

        Competence competence = carriereMapper.toCompetenceEntity(req);
        carriere.addCompetence(competence);
        competenceRepository.save(competence);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Competence", competence.getId(),
                "Ajout compétence \"" + req.getNom() + "\" pour carrière " + carriere.getId(),
                httpReq);

        log.info("Compétence ajoutée : {} pour employé {} par {}",
                req.getNom(), employeId, performedBy);
        return carriereMapper.toCompetenceResponse(competence);
    }

    /** Mise à jour d'une compétence existante */
    @Override
    public CompetenceResponse updateCompetence(String employeId,
                                                String competenceId,
                                                CompetenceRequest req,
                                                String performedBy,
                                                HttpServletRequest httpReq) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        Competence competence = competenceRepository
                .findByIdAndCarriereId(competenceId, carriere.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compétence", "id", competenceId));

        carriereMapper.updateCompetenceFromRequest(req, competence);
        competenceRepository.save(competence);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Competence", competenceId,
                "Mise à jour compétence \"" + competence.getNom() + "\"", httpReq);

        return carriereMapper.toCompetenceResponse(competence);
    }

    /** Suppression d'une compétence */
    @Override
    public void deleteCompetence(String employeId, String competenceId,
                                  String performedBy, HttpServletRequest httpReq) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        Competence competence = competenceRepository
                .findByIdAndCarriereId(competenceId, carriere.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compétence", "id", competenceId));

        competenceRepository.delete(competence);

        auditLogService.log(performedBy, AuditAction.DELETE,
                "Competence", competenceId,
                "Suppression compétence \"" + competence.getNom() + "\"", httpReq);
    }

    /** Liste paginée des compétences d'un employé */
    @Override
    @Transactional(readOnly = true)
    public Page<CompetenceResponse> getCompetences(String employeId,
                                                    int page, int size) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        return competenceRepository
                .findByCarriereId(carriere.getId(),
                        PageRequest.of(page, size, Sort.by("nom").ascending()))
                .map(carriereMapper::toCompetenceResponse);
    }

    // ---------------------------------------------------------------
    //  US-2 : Ajouter un besoin de formation
    // ----------------------------------------------------------------
   @Override
    public BesoinFormationResponse addBesoinFormation(String employeId,
                                                       BesoinFormationRequest req,
                                                       String performedBy,
                                                       HttpServletRequest httpReq) {
        Carriere carriere = getOrInitCarriere(employeId, performedBy, httpReq);

        BesoinFormation besoin = carriereMapper.toBesoinEntity(req);
        carriere.addBesoinFormation(besoin);
        besoinRepository.save(besoin);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "BesoinFormation", besoin.getId(),
                "Ajout besoin formation \"" + req.getType() + "\" pour carrière "
                + carriere.getId(), httpReq);

        log.info("Besoin formation ajouté : {} pour employé {} par {}",
                req.getType(), employeId, performedBy);
        return carriereMapper.toBesoinResponse(besoin);
    }

    /** Mise à jour d'un besoin (notamment son statut) */
    @Override
    public BesoinFormationResponse updateBesoinFormation(String employeId,
                                                          String besoinId,
                                                          BesoinFormationRequest req,
                                                          String performedBy,
                                                          HttpServletRequest httpReq) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        BesoinFormation besoin = besoinRepository
                .findByIdAndCarriereId(besoinId, carriere.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "BesoinFormation", "id", besoinId));

        carriereMapper.updateBesoinFromRequest(req, besoin);
        besoinRepository.save(besoin);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "BesoinFormation", besoinId,
                "Mise à jour besoin formation \"" + besoin.getType() + "\"", httpReq);

        return carriereMapper.toBesoinResponse(besoin);
    }

    /** Liste paginée avec filtre optionnel sur le statut */
    @Override
    @Transactional(readOnly = true)
    public Page<BesoinFormationResponse> getBesoinsFormation(String employeId,
                                                              StatutBesoin statut,
                                                              int page, int size) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("echeance").ascending());

        Page<BesoinFormation> result = (statut != null)
                ? besoinRepository.findByCarriereIdAndStatut(
                        carriere.getId(), statut, pageable)
                : besoinRepository.findByCarriereId(
                        carriere.getId(), pageable);

        return result.map(carriereMapper::toBesoinResponse);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-3 : Ajouter une mobilité interne
    // ══════════════════════════════════════════════════════════════════════
   @Override
    public MobiliteResponse addMobilite(String employeId,
                                         MobiliteRequest req,
                                         String performedBy,
                                         HttpServletRequest httpReq) {
        Carriere carriere = getOrInitCarriere(employeId, performedBy, httpReq);

        Mobilite mobilite = carriereMapper.toMobiliteEntity(req);
        carriere.addMobilite(mobilite);
        mobiliteRepository.save(mobilite);

        // Mise à jour automatique du poste actuel après une mobilité
        updatePosteApresMovilite(carriere, req);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Mobilite", mobilite.getId(),
                "Mobilité interne : " + req.getAncienPoste()
                + " → " + req.getNouveauPoste(), httpReq);

        log.info("Mobilité enregistrée pour employé {} : {} → {} par {}",
                employeId, req.getAncienPoste(), req.getNouveauPoste(), performedBy);
        return carriereMapper.toMobiliteResponse(mobilite);
    }

    /** Historique des mobilités (ordre chronologique inverse) */
    @Override
    @Transactional(readOnly = true)
    public Page<MobiliteResponse> getMobilites(String employeId, int page, int size) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        return mobiliteRepository
                .findByCarriereIdOrderByDateDesc(carriere.getId(),
                        PageRequest.of(page, size))
                .map(carriereMapper::toMobiliteResponse);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-4 : Ajouter un objectif (dans le plan de carrière)
    // ══════════════════════════════════════════════════════════════════════

    public ObjectifResponse addObjectif(String employeId,
                                         ObjectifRequest req,
                                         String performedBy,
                                         HttpServletRequest httpReq) {
        Carriere carriere = getOrInitCarriere(employeId, performedBy, httpReq);
        PlanCarriere plan = getOrCreatePlan(carriere);

        Objectif objectif = carriereMapper.toObjectifEntity(req);
        objectif.setPlanCarriere(plan);
        plan.getObjectifs().add(objectif);
        objectifRepository.save(objectif);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Objectif", objectif.getId(),
                "Ajout objectif : " + truncate(req.getDescription(), 80), httpReq);

        log.info("Objectif ajouté pour employé {} par {}", employeId, performedBy);
        return carriereMapper.toObjectifResponse(objectif);
    }

    /** Mise à jour du statut ou description d'un objectif */
    public ObjectifResponse updateObjectif(String employeId,
                                            String objectifId,
                                            ObjectifRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        PlanCarriere plan = getPlanCarriere(carriere);

        Objectif objectif = objectifRepository
                .findByIdAndPlanCarriereId(objectifId, plan.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Objectif", "id", objectifId));

        carriereMapper.updateObjectifFromRequest(req, objectif);
        objectifRepository.save(objectif);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Objectif", objectifId,
                "Mise à jour objectif statut=" + objectif.getStatut(), httpReq);

        return carriereMapper.toObjectifResponse(objectif);
    }

    /** Objectifs du plan de carrière, filtrables par statut */
    @Transactional(readOnly = true)
    public Page<ObjectifResponse> getObjectifs(String employeId,
                                                StatutObjectif statut,
                                                int page, int size) {
        Carriere carriere = findCarriereByEmployeId(employeId);
        PlanCarriere plan = getPlanCarriere(carriere);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("echeance").ascending());

        Page<Objectif> result = (statut != null)
                ? objectifRepository.findByPlanCarriereIdAndStatut(
                        plan.getId(), statut, pageable)
                : objectifRepository.findByPlanCarriereId(plan.getId(), pageable);

        return result.map(carriereMapper::toObjectifResponse);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-5 : Modifier une carrière (poste actuel + chemin de progression)
    // ══════════════════════════════════════════════════════════════════════
    @Override
    public CarriereResponse updateCarriere(String employeId,
                                            UpdateCarriereRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq) {
        Carriere carriere = findCarriereByEmployeId(employeId);

        // ── Mise à jour du poste actuel ────────────────────────────────────
        if (req.getPosteActuel() != null) {
            if (carriere.getPosteActuel() == null) {
                PosteActuel poste = carriereMapper.toPosteEntity(req.getPosteActuel());
                carriere.setPosteActuel(poste);
            } else {
                carriereMapper.updatePosteFromRequest(
                        req.getPosteActuel(), carriere.getPosteActuel());
            }
        }

        // ── Mise à jour du chemin de progression ───────────────────────────
        if (req.getCheminProgression() != null) {
            PlanCarriere plan = getOrCreatePlan(carriere);
            if (plan.getCheminProgression() == null) {
                CheminProgression chemin =
                        carriereMapper.toCheminEntity(req.getCheminProgression());
                plan.setCheminProgression(chemin);
            } else {
                carriereMapper.updateCheminFromRequest(
                        req.getCheminProgression(), plan.getCheminProgression());
            }
        }

        Carriere saved = carriereRepository.save(carriere);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Carriere", carriere.getId(),
                "Modification carrière employé : " + carriere.getEmploye().getMatricule(),
                httpReq);

        log.info("Carrière modifiée pour employé {} par {}", employeId, performedBy);
        return carriereMapper.toCarriereResponse(saved);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  LECTURE — Vue complète de la carrière
    // ══════════════════════════════════════════════════════════════════════

    @Transactional(readOnly = true)
    @Override
    public CarriereResponse getCarriereByEmployeId(String employeId) {
        Carriere carriere = carriereRepository.findFullByEmployeId(employeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carriere", "employeId", employeId));
        return carriereMapper.toCarriereResponse(carriere);
    }

    @Transactional(readOnly = true)
    @Override
    public CarriereResponse getCarriereById(String carriereId) {
        return carriereMapper.toCarriereResponse(
                carriereRepository.findById(carriereId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Carriere", "id", carriereId)));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HELPERS PRIVÉS
    // ══════════════════════════════════════════════════════════════════════

    /** Récupère la carrière OU l'initialise si elle n'existe pas encore. */
    private Carriere getOrInitCarriere(String employeId,
                                        String performedBy,
                                        HttpServletRequest httpReq) {
        return carriereRepository.findByEmployeId(employeId)
                .orElseGet(() -> {
                    Employe employe = findEmploye(employeId);
                    Carriere c = Carriere.builder().employe(employe).build();
                    Carriere saved = carriereRepository.save(c);
                    auditLogService.log(performedBy, AuditAction.CREATE,
                            "Carriere", saved.getId(),
                            "Auto-init carrière pour " + employe.getMatricule(), httpReq);
                    return saved;
                });
    }

    private Carriere findCarriereByEmployeId(String employeId) {
        return carriereRepository.findByEmployeId(employeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carriere", "employeId", employeId));
    }

    private Employe findEmploye(String employeId) {
        return employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employe", "id", employeId));
    }

    private PlanCarriere getOrCreatePlan(Carriere carriere) {
        if (carriere.getPlanCarriere() == null) {
            PlanCarriere plan = PlanCarriere.builder().build();
            carriere.setPlanCarriere(plan);
            carriereRepository.save(carriere);
        }
        return carriere.getPlanCarriere();
    }

    private PlanCarriere getPlanCarriere(Carriere carriere) {
        if (carriere.getPlanCarriere() == null) {
            throw new BadRequestException(
                    "Aucun plan de carrière défini pour cet employé");
        }
        return carriere.getPlanCarriere();
    }

    /** Met à jour le poste actuel automatiquement après une mobilité. */
    private void updatePosteApresMovilite(Carriere carriere, MobiliteRequest req) {
        PosteActuel poste = carriere.getPosteActuel();
        if (poste == null) {
            poste = new PosteActuel();
            carriere.setPosteActuel(poste);
        }
        poste.setTitre(req.getNouveauPoste());
        poste.setDateDebut(req.getDate());
    }

    private String truncate(String s, int max) {
        return (s != null && s.length() > max) ? s.substring(0, max) + "…" : s;   

}
}
