package com.hrm.ecorh.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.DecisionDemandeEmployeRequest;
import com.hrm.ecorh.dto.request.DemandeCompetenceRequest;
import com.hrm.ecorh.dto.request.DemandeFormationRequest;
import com.hrm.ecorh.dto.request.DemandeMobiliteRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.UpdateProfilRequest;
import com.hrm.ecorh.dto.response.DemandeCompetenceResponse;
import com.hrm.ecorh.dto.response.DemandeFormationResponse;
import com.hrm.ecorh.dto.response.DemandeMobiliteResponse;
import com.hrm.ecorh.dto.response.ProfilResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.DemandeCompetence;
import com.hrm.ecorh.entities.DemandeFormation;
import com.hrm.ecorh.entities.DemandeMobilite;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.StatutDemande;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.EmployeModuleMapper;
import com.hrm.ecorh.repository.DemandeCompetenceRepository;
import com.hrm.ecorh.repository.DemandeFormationRepository;
import com.hrm.ecorh.repository.DemandeMobiliteRepository;
import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.service.AuditLogService;
import com.hrm.ecorh.service.CarriereService;
import com.hrm.ecorh.service.EmployeService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements EmployeService{

    private final EmployeRepository            employeRepository;
    private final DemandeFormationRepository   demandeFormationRepository;
    private final DemandeMobiliteRepository    demandeMobiliteRepository;
    private final DemandeCompetenceRepository  demandeCompetenceRepository;

    private final EmployeModuleMapper mapper;
    private final CarriereService     carriereService;
    private final AuditLogService     auditLogService;

    //  US-13 : Modifier son profil

     /**
     * Permet à l'employé de mettre à jour ses informations personnelles.
     * Seuls les champs non-sensibles sont modifiables (pas de matricule,
     * email, rôle ni poste — ces champs sont gérés par le RH).
     */
    public ProfilResponse updateProfil(String employeId,
                                        UpdateProfilRequest req,
                                        String performedBy,
                                        HttpServletRequest httpReq) {
        Employe employe = findEmploye(employeId);

        mapper.updateProfilFromRequest(req, employe);
        Employe saved = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Employe", employeId,
                "Mise à jour profil par l'employé : " + employe.getMatricule(),
                httpReq);

        log.info("Profil mis à jour par {} ({})", employe.getMatricule(), performedBy);
        return toProfilResponse(saved);
    }

      /**
     * Consultation du profil d'un employé.
     */
     @Transactional(readOnly = true)
    public ProfilResponse getProfil(String employeId) {
        return toProfilResponse(findEmploye(employeId));
    }
 
    //  US-7 : Soumettre une demande de formation
 
    public DemandeFormationResponse soumettreDemandeFormation(
            String employeId,
            DemandeFormationRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        Employe employe = findEmploye(employeId);

        DemandeFormation demande = mapper.toFormationEntity(req);
        demande.setEmployeId(employeId);

        DemandeFormation saved = demandeFormationRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "DemandeFormation", saved.getId(),
                "Demande formation \"" + req.getType()
                + "\" soumise par " + employe.getMatricule(), httpReq);

        log.info("Demande formation soumise par {}", employe.getMatricule());
        return enrichFormation(saved, employe);
    }

     /**
     * Annuler une demande de formation EN_ATTENTE (par l'employé).
     */

     public DemandeFormationResponse annulerDemandeFormation(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq) {

        DemandeFormation demande =
                demandeFormationRepository.findByIdAndEmployeId(demandeId, employeId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "DemandeFormation", "id", demandeId));

        verifierAnnulable(demande.getStatut(), "formation");

        demande.setStatut(StatutDemande.ANNULEE);
        demande.setDateTraitement(LocalDateTime.now());
        DemandeFormation saved = demandeFormationRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeFormation", demandeId,
                "Annulation demande formation", httpReq);

        return enrichFormation(saved, findEmploye(employeId));
    }

    /**
     * RH : Traiter (approuver / refuser) une demande de formation.
     * Si approuvée, intègre automatiquement dans la Carrière.
     */

     public DemandeFormationResponse traiterDemandeFormation(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        validerDecision(req.getDecision());

        DemandeFormation demande = demandeFormationRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DemandeFormation", "id", demandeId));

        verifierEnAttente(demande.getStatut(), "formation");

        demande.setStatut(req.getDecision());
        demande.setCommentaireRH(req.getCommentaireRH());
        demande.setTraitePar(performedBy);
        demande.setDateTraitement(LocalDateTime.now());

        // Intégration automatique dans la Carrière si approuvée
        if (req.getDecision() == StatutDemande.APPROUVEE) {
            BesoinFormationRequest bfReq = new BesoinFormationRequest();
            bfReq.setType(demande.getType());
            bfReq.setDescription(demande.getDescription());
            bfReq.setPriorite(demande.getPriorite());
            bfReq.setEcheance(demande.getEcheance());

            var bfResp = carriereService.addBesoinFormation(
                    demande.getEmployeId(), bfReq, performedBy, httpReq);
            demande.setBesoinFormationCarriereId(bfResp.getId());

            log.info("Demande formation {} approuvée → BesoinFormation {} créé",
                    demandeId, bfResp.getId());
        }

        DemandeFormation saved = demandeFormationRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeFormation", demandeId,
                "Décision : " + req.getDecision()
                + " pour employé " + demande.getEmployeId(), httpReq);

        return enrichFormation(saved, findEmploye(demande.getEmployeId()));
    }

    /**
     * Lister les demandes de formation (vue employé ou vue RH).
     */
    @Transactional(readOnly = true)
    public Page<DemandeFormationResponse> getMesDemandesFormation(
            String employeId, StatutDemande statut, int page, int size) {
        Employe employe = findEmploye(employeId);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        Page<DemandeFormation> result = (statut != null)
                ? demandeFormationRepository.findByEmployeIdAndStatut(
                        employeId, statut, pageable)
                : demandeFormationRepository.findByEmployeId(employeId, pageable);

        return result.map(d -> enrichFormation(d, employe));
    }

    @Transactional(readOnly = true)
    public Page<DemandeFormationResponse> getAllDemandesFormation(
            StatutDemande statut, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").ascending());

        Page<DemandeFormation> result = (statut != null)
                ? demandeFormationRepository.findByStatut(statut, pageable)
                : demandeFormationRepository.findAll(pageable);

        return result.map(d -> {
            Employe e = employeRepository.findById(d.getEmployeId())
                    .orElse(null);
            return enrichFormation(d, e);
        });
    }

    //US-11 : Soumettre une demande de mobilité
   
    public DemandeMobiliteResponse soumettreDemandeMobilite(
            String employeId,
            DemandeMobiliteRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        Employe employe = findEmploye(employeId);

        // Vérification doublon : même nouveau poste EN_ATTENTE
        if (demandeMobiliteRepository
                .existsByEmployeIdAndNouveauPosteIgnoreCaseAndStatut(
                        employeId, req.getNouveauPoste(), StatutDemande.EN_ATTENTE)) {
            throw new ConflictException(
                    "Une demande de mobilité vers \"" + req.getNouveauPoste()
                    + "\" est déjà en attente");
        }

        DemandeMobilite demande = mapper.toMobiliteEntity(req);
        demande.setEmployeId(employeId);

        DemandeMobilite saved = demandeMobiliteRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "DemandeMobilite", saved.getId(),
                "Demande mobilité → \"" + req.getNouveauPoste()
                + "\" soumise par " + employe.getMatricule(), httpReq);

        log.info("Demande mobilité soumise par {}", employe.getMatricule());
        return enrichMobilite(saved, employe);
    }

    public DemandeMobiliteResponse annulerDemandeMobilite(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq) {

        DemandeMobilite demande =
                demandeMobiliteRepository.findByIdAndEmployeId(demandeId, employeId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "DemandeMobilite", "id", demandeId));

        verifierAnnulable(demande.getStatut(), "mobilité");

        demande.setStatut(StatutDemande.ANNULEE);
        demande.setDateTraitement(LocalDateTime.now());
        DemandeMobilite saved = demandeMobiliteRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeMobilite", demandeId,
                "Annulation demande mobilité", httpReq);

        return enrichMobilite(saved, findEmploye(employeId));
    }

    /**
     * RH : Traiter une demande de mobilité.
     * Si approuvée → intègre comme Mobilite dans la Carrière.
     */

     public DemandeMobiliteResponse traiterDemandeMobilite(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        validerDecision(req.getDecision());

        DemandeMobilite demande = demandeMobiliteRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DemandeMobilite", "id", demandeId));

        verifierEnAttente(demande.getStatut(), "mobilité");

        demande.setStatut(req.getDecision());
        demande.setCommentaireRH(req.getCommentaireRH());
        demande.setTraitePar(performedBy);
        demande.setDateTraitement(LocalDateTime.now());

        if (req.getDecision() == StatutDemande.APPROUVEE) {
            MobiliteRequest mobReq = new MobiliteRequest();
            mobReq.setType(demande.getType());
            mobReq.setAncienPoste(demande.getAncienPoste());
            mobReq.setNouveauPoste(demande.getNouveauPoste());
            mobReq.setDate(demande.getDateSouhaitee() != null
                    ? demande.getDateSouhaitee()
                    : java.time.LocalDate.now());
            mobReq.setRaison(demande.getRaison());

            var mobResp = carriereService.addMobilite(
                    demande.getEmployeId(), mobReq, performedBy, httpReq);
            demande.setMobiliteCarriereId(mobResp.getId());

            log.info("Demande mobilité {} approuvée → Mobilite {} créée",
                    demandeId, mobResp.getId());
        }

        DemandeMobilite saved = demandeMobiliteRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeMobilite", demandeId,
                "Décision : " + req.getDecision()
                + " pour employé " + demande.getEmployeId(), httpReq);

        return enrichMobilite(saved, findEmploye(demande.getEmployeId()));
    }

    @Transactional(readOnly = true)
    public Page<DemandeMobiliteResponse> getMesDemandeMobilite(
            String employeId, StatutDemande statut, int page, int size) {
        Employe employe = findEmploye(employeId);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        Page<DemandeMobilite> result = (statut != null)
                ? demandeMobiliteRepository.findByEmployeIdAndStatut(
                        employeId, statut, pageable)
                : demandeMobiliteRepository.findByEmployeId(employeId, pageable);

        return result.map(d -> enrichMobilite(d, employe));
    }

    @Transactional(readOnly = true)
    public Page<DemandeMobiliteResponse> getAllDemandeMobilite(
            StatutDemande statut, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").ascending());

        Page<DemandeMobilite> result = (statut != null)
                ? demandeMobiliteRepository.findByStatut(statut, pageable)
                : demandeMobiliteRepository.findAll(pageable);

        return result.map(d -> {
            Employe e = employeRepository.findById(d.getEmployeId()).orElse(null);
            return enrichMobilite(d, e);
        });
    }

     //  US-12 : Soumettre une demande de compétence

     public DemandeCompetenceResponse soumettreDemandeCompetence(
            String employeId,
            DemandeCompetenceRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        Employe employe = findEmploye(employeId);

        // Vérification doublon : même compétence EN_ATTENTE
        if (demandeCompetenceRepository
                .existsByEmployeIdAndNomIgnoreCaseAndStatut(
                        employeId, req.getNom(), StatutDemande.EN_ATTENTE)) {
            throw new ConflictException(
                    "Une demande de compétence \"" + req.getNom()
                    + "\" est déjà en attente");
        }

        DemandeCompetence demande = mapper.toCompetenceEntity(req);
        demande.setEmployeId(employeId);

        DemandeCompetence saved = demandeCompetenceRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "DemandeCompetence", saved.getId(),
                "Demande compétence \"" + req.getNom()
                + "\" soumise par " + employe.getMatricule(), httpReq);

        log.info("Demande compétence soumise par {}", employe.getMatricule());
        return enrichCompetence(saved, employe);
    }

    public DemandeCompetenceResponse annulerDemandeCompetence(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq) {

        DemandeCompetence demande =
                demandeCompetenceRepository.findByIdAndEmployeId(demandeId, employeId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "DemandeCompetence", "id", demandeId));

        verifierAnnulable(demande.getStatut(), "compétence");

        demande.setStatut(StatutDemande.ANNULEE);
        demande.setDateTraitement(LocalDateTime.now());
        DemandeCompetence saved = demandeCompetenceRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeCompetence", demandeId,
                "Annulation demande compétence", httpReq);

        return enrichCompetence(saved, findEmploye(employeId));
    }

     /**
     * RH : Traiter une demande de compétence.
     * Si approuvée → ajoute la Compétence dans la Carrière.
     */

     public DemandeCompetenceResponse traiterDemandeCompetence(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        validerDecision(req.getDecision());

        DemandeCompetence demande = demandeCompetenceRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DemandeCompetence", "id", demandeId));

        verifierEnAttente(demande.getStatut(), "compétence");

        demande.setStatut(req.getDecision());
        demande.setCommentaireRH(req.getCommentaireRH());
        demande.setTraitePar(performedBy);
        demande.setDateTraitement(LocalDateTime.now());

        if (req.getDecision() == StatutDemande.APPROUVEE) {
            CompetenceRequest cmpReq = new CompetenceRequest();
            cmpReq.setNom(demande.getNom());
            cmpReq.setNiveau(demande.getNiveau());
            cmpReq.setDateAcquisition(demande.getDateAcquisition());

            var cmpResp = carriereService.addCompetence(
                    demande.getEmployeId(), cmpReq, performedBy, httpReq);
            demande.setCompetenceCarriereId(cmpResp.getId());

            log.info("Demande compétence {} approuvée → Competence {} créée",
                    demandeId, cmpResp.getId());
        }

        DemandeCompetence saved = demandeCompetenceRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeCompetence", demandeId,
                "Décision : " + req.getDecision()
                + " pour employé " + demande.getEmployeId(), httpReq);

        return enrichCompetence(saved, findEmploye(demande.getEmployeId()));
    }

    @Transactional(readOnly = true)
    public Page<DemandeCompetenceResponse> getMesDemandesCompetence(
            String employeId, StatutDemande statut, int page, int size) {
        Employe employe = findEmploye(employeId);
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        Page<DemandeCompetence> result = (statut != null)
                ? demandeCompetenceRepository.findByEmployeIdAndStatut(
                        employeId, statut, pageable)
                : demandeCompetenceRepository.findByEmployeId(employeId, pageable);

        return result.map(d -> enrichCompetence(d, employe));
    }

    @Transactional(readOnly = true)
    public Page<DemandeCompetenceResponse> getAllDemandesCompetence(
            StatutDemande statut, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").ascending());

        Page<DemandeCompetence> result = (statut != null)
                ? demandeCompetenceRepository.findByStatut(statut, pageable)
                : demandeCompetenceRepository.findAll(pageable);

        return result.map(d -> {
            Employe e = employeRepository.findById(d.getEmployeId()).orElse(null);
            return enrichCompetence(d, e);
        });
    }

     //  HELPERS PRIVÉS
private Employe findEmploye(String id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employe", "id", id));
    }

    private ProfilResponse toProfilResponse(Employe e) {
        return mapper.toProfilResponse(e);
    }

    /** Enrichit la réponse formation avec le nom complet de l'employé. */
    private DemandeFormationResponse enrichFormation(
            DemandeFormation d, Employe e) {
        DemandeFormationResponse r = mapper.toFormationResponse(d);
        if (e != null) r.setEmployeNomComplet(e.getPrenom() + " " + e.getNom());
        return r;
    }

    /** Enrichit la réponse mobilité avec le nom complet. */
    private DemandeMobiliteResponse enrichMobilite(
            DemandeMobilite d, Employe e) {
        DemandeMobiliteResponse r = mapper.toMobiliteResponse(d);
        if (e != null) r.setEmployeNomComplet(e.getPrenom() + " " + e.getNom());
        return r;
    }

    /** Enrichit la réponse compétence avec le nom complet. */
    private DemandeCompetenceResponse enrichCompetence(
            DemandeCompetence d, Employe e) {
        DemandeCompetenceResponse r = mapper.toCompetenceResponse(d);
        if (e != null) r.setEmployeNomComplet(e.getPrenom() + " " + e.getNom());
        return r;
    }

    private void validerDecision(StatutDemande decision) {
        if (decision != StatutDemande.APPROUVEE
                && decision != StatutDemande.REFUSEE) {
            throw new BadRequestException(
                    "La décision doit être APPROUVEE ou REFUSEE");
        }
    }

    private void verifierEnAttente(StatutDemande statut, String type) {
        if (statut != StatutDemande.EN_ATTENTE) {
            throw new BadRequestException(
                    "La demande de " + type
                    + " a déjà été traitée (état : " + statut + ")");
        }
    }

    private void verifierAnnulable(StatutDemande statut, String type) {
        if (statut != StatutDemande.EN_ATTENTE) {
            throw new BadRequestException(
                    "Seule une demande de " + type
                    + " EN_ATTENTE peut être annulée (état actuel : "
                    + statut + ")");
        }
    }

}
