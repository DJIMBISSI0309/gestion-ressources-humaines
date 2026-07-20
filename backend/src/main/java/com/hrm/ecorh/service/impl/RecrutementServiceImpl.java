package com.hrm.ecorh.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CandidatRequest;
import com.hrm.ecorh.dto.request.CandidatSearchRequest;
import com.hrm.ecorh.dto.request.FicheEntretienRequest;
import com.hrm.ecorh.dto.request.RendezVousRequest;
import com.hrm.ecorh.dto.request.UpdateCandidatRequest;
import com.hrm.ecorh.dto.request.UpdateRendezVousRequest;
import com.hrm.ecorh.dto.response.CandidatResponse;
import com.hrm.ecorh.dto.response.CandidatSummaryResponse;
import com.hrm.ecorh.dto.response.RendezVousResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.Candidat;
import com.hrm.ecorh.entities.DecisionEntretien;
import com.hrm.ecorh.entities.FicheEntretien;
import com.hrm.ecorh.entities.RendezVous;
import com.hrm.ecorh.entities.StatutCandidature;
import com.hrm.ecorh.entities.StatutRendezVous;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.RecrutementMapper;
import com.hrm.ecorh.repository.CandidatRepository;
import com.hrm.ecorh.repository.RendezVousRepository;
import com.hrm.ecorh.service.AuditLogService;
import com.hrm.ecorh.service.FileStorageService;
import com.hrm.ecorh.service.RecrutementService;
import com.hrm.ecorh.specification.CandidatSpecification;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RecrutementServiceImpl implements RecrutementService {
    private final CandidatRepository candidatRepository;
    private final RendezVousRepository rendezvousRepository;
    private final RecrutementMapper recrutementMapper;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;
    
    @Override
    public CandidatResponse createCandidat(CandidatRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq) {
        validateUnicite(req.getEmail(), req.getMatricule(), req.getCin(), null);

        Candidat candidat = recrutementMapper.toEntity(req);
        Candidat saved    = candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Candidat", saved.getId(),
                "Nouvelle candidature : " + saved.getMatricule()
                + " — poste : " + saved.getPost(), httpReq);

        log.info("Candidature créée : {} par {}", saved.getMatricule(), performedBy);
        return recrutementMapper.toCandidatResponse(saved);
    }
    @Override
    public CandidatResponse uploadCv(String candidatId, MultipartFile file,
                                      String performedBy,
                                      HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        if (candidat.getCv() != null) fileStorageService.deletePhoto(candidat.getCv());
        String filename = fileStorageService.storePhoto(file,
                "cv_" + candidat.getMatricule());
        candidat.setCv(filename);
        Candidat saved = candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.UPLOAD_PHOTO,
                "Candidat", candidatId, "Upload CV : " + filename, httpReq);

        return recrutementMapper.toCandidatResponse(saved);
    }
     
    @Override
     public CandidatResponse uploadLettreMotivation(String candidatId,
                                                    MultipartFile file,
                                                    String performedBy,
                                                    HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        if (candidat.getLettreMotivation() != null)
            fileStorageService.deletePhoto(candidat.getLettreMotivation());
        String filename = fileStorageService.storePhoto(file,
                "lettre_" + candidat.getMatricule());
        candidat.setLettreMotivation(filename);
        Candidat saved = candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.UPLOAD_PHOTO,
                "Candidat", candidatId,
                "Upload lettre motivation : " + filename, httpReq);

        return recrutementMapper.toCandidatResponse(saved);
    }
    @Override
     public CandidatResponse uploadDiplome(String candidatId, MultipartFile file,
                                           String performedBy,
                                           HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        if (candidat.getDiplome() != null)
            fileStorageService.deletePhoto(candidat.getDiplome());
        String filename = fileStorageService.storePhoto(file,
                "diplome_" + candidat.getMatricule());
        candidat.setDiplome(filename);
        Candidat saved = candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.UPLOAD_PHOTO,
                "Candidat", candidatId, "Upload diplôme : " + filename, httpReq);

        return recrutementMapper.toCandidatResponse(saved);
    }

     @Override
     public CandidatResponse updateCandidat(String candidatId,
                                            UpdateCandidatRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        // Unicité email si modifié
        if (req.getEmail() != null
                && !req.getEmail().equals(candidat.getEmail())
                && candidatRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("L'email " + req.getEmail()
                    + " est déjà utilisé par un autre candidat");
        }

        recrutementMapper.updateCandidatFromRequest(req, candidat);
        Candidat saved = candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Candidat", candidatId,
                "Modification candidature " + candidat.getMatricule(), httpReq);

        return recrutementMapper.toCandidatResponse(saved);
    }
    @Override
     public void deleteCandidat(String candidatId,
                                String performedBy,
                                HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        // Nettoyage des fichiers
        if (candidat.getCv()              != null) fileStorageService.deletePhoto(candidat.getCv());
        if (candidat.getLettreMotivation() != null) fileStorageService.deletePhoto(candidat.getLettreMotivation());
        if (candidat.getDiplome()         != null) fileStorageService.deletePhoto(candidat.getDiplome());

        candidatRepository.delete(candidat);

        auditLogService.log(performedBy, AuditAction.DELETE,
                "Candidat", candidatId,
                "Suppression candidature " + candidat.getMatricule(), httpReq);

        log.info("Candidature {} supprimée par {}", candidat.getMatricule(), performedBy);
    }
     
    @Override
     public RendezVousResponse planifierRendezVous(String candidatId,
                                                   RendezVousRequest req,
                                                   String performedBy,
                                                   HttpServletRequest httpReq) {
        Candidat candidat = findById(candidatId);

        // Vérification conflit horaire
        boolean conflit = rendezvousRepository.existsConflict(
                req.getDate(), req.getHeure(), "NO_ID");
        if (conflit) {
            throw new ConflictException(
                    "Un entretien est déjà planifié le "
                    + req.getDate() + " à " + req.getHeure());
        }

        // Mise à jour statut candidature → ENTRETIEN
        if (candidat.getStatut() == StatutCandidature.SOUMISE
                || candidat.getStatut() == StatutCandidature.EN_COURS) {
            candidat.setStatut(StatutCandidature.ENTRETIEN);
        }

        RendezVous rdv = recrutementMapper.toRendezVousEntity(req);
        candidat.addRendezVous(rdv);
        rendezvousRepository.save(rdv);
        candidatRepository.save(candidat);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "RendezVous", rdv.getId(),
                "Entretien planifié : " + req.getTypeEntretien()
                + " le " + req.getDate() + " à " + req.getHeure()
                + " pour " + candidat.getMatricule(), httpReq);

        log.info("Entretien planifié pour {} le {} par {}",
                candidat.getMatricule(), req.getDate(), performedBy);
        return recrutementMapper.toRendezVousResponse(rdv);
    }
    @Override
     public RendezVousResponse updateRendezVous(String candidatId,
                                                String rdvId,
                                                UpdateRendezVousRequest req,
                                                String performedBy,
                                                HttpServletRequest httpReq) {
        RendezVous rdv = findRendezVous(rdvId, candidatId);

        // Vérifier conflit si date/heure changés
        if ((req.getDate() != null || req.getHeure() != null)) {
            LocalDate    newDate  = req.getDate()  != null ? req.getDate()  : rdv.getDate();
            java.time.LocalTime newHeure = req.getHeure() != null ? req.getHeure() : rdv.getHeure();
            if (rendezvousRepository.existsConflict(newDate, newHeure, rdvId)) {
                throw new ConflictException("Conflit horaire : un entretien existe déjà à ce créneau");
            }
        }
        recrutementMapper.updateRendezVousFromRequest(req, rdv);
        RendezVous saved = rendezvousRepository.save(rdv);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "RendezVous", rdvId,
                "Mise à jour rendez-vous statut=" + rdv.getStatut(), httpReq);

        return recrutementMapper.toRendezVousResponse(saved);
    }
     
    @Override
     public RendezVousResponse annulerRendezVous(String candidatId, String rdvId,
                                                 String performedBy,
                                                 HttpServletRequest httpReq) {
        RendezVous rdv = findRendezVous(rdvId, candidatId);

        if (rdv.getStatut() == StatutRendezVous.ANNULE) {
            throw new BadRequestException("Ce rendez-vous est déjà annulé");
        }
        if (rdv.getStatut() == StatutRendezVous.REALISE) {
            throw new BadRequestException("Impossible d'annuler un entretien déjà réalisé");
        }

        rdv.setStatut(StatutRendezVous.ANNULE);
        rdv.setIsActive(false);
        rendezvousRepository.save(rdv);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "RendezVous", rdvId, "Annulation rendez-vous", httpReq);

        return recrutementMapper.toRendezVousResponse(rdv);
    }
     @Override
     public RendezVousResponse evaluerCandidat(String candidatId,
                                               String rdvId,
                                               FicheEntretienRequest req,
                                               String performedBy,
                                               HttpServletRequest httpReq) {
        RendezVous rdv = findRendezVous(rdvId, candidatId);

        // Un entretien non réalisé ne peut pas être évalué
        if (rdv.getStatut() == StatutRendezVous.ANNULE) {
            throw new BadRequestException("Impossible d'évaluer un entretien annulé");
        }

        if (rdv.getFicheEntretien() != null) {
            // Mise à jour de la fiche existante
            recrutementMapper.updateFicheFromRequest(req, rdv.getFicheEntretien());
        } else {
            // Création d'une nouvelle fiche
            FicheEntretien fiche = recrutementMapper.toFicheEntity(req);
            rdv.setFicheEntretien(fiche);
        }

        // Marquer l'entretien comme réalisé
        rdv.setStatut(StatutRendezVous.REALISE);

        // Mise à jour statut candidature selon la décision
        updateStatutCandidatureApresEvaluation(
                rdv.getCandidat(), req.getDecision());

        RendezVous saved = rendezvousRepository.save(rdv);
        candidatRepository.save(rdv.getCandidat());

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "FicheEntretien", rdvId,
                "Évaluation candidat " + rdv.getCandidat().getMatricule()
                + " — décision : " + req.getDecision(), httpReq);

        log.info("Entretien {} évalué par {} — décision : {}",
                rdvId, performedBy, req.getDecision());
        return recrutementMapper.toRendezVousResponse(saved);
    }

    @Transactional(readOnly = true)
    @Override
    public CandidatResponse getCandidatById(String id) {
        return recrutementMapper.toCandidatResponse(
                candidatRepository.findFullById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Candidat", "id", id)));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CandidatSummaryResponse> searchCandidats(CandidatSearchRequest req) {
        Sort sort = req.getSortDir().equalsIgnoreCase("desc")
                ? Sort.by(req.getSortBy()).descending()
                : Sort.by(req.getSortBy()).ascending();
        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), sort);

        return candidatRepository
                .findAll(CandidatSpecification.build(req), pageable)
                .map(recrutementMapper::toCandidatSummary);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CandidatSummaryResponse> fullTextSearch(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());
        return candidatRepository
                .searchFullText(q, pageable)
                .map(recrutementMapper::toCandidatSummary);
    }

    @Transactional(readOnly = true)
    @Override
    public List<RendezVousResponse> getPlanningDuJour() {
        return rendezvousRepository
                .findByDateAndIsActiveTrue(LocalDate.now())
                .stream()
                .map(recrutementMapper::toRendezVousResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<RendezVousResponse> getPlanning(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException(
                    "La date de début doit être antérieure à la date de fin");
        }
        return rendezvousRepository.findPlanning(from, to)
                .stream()
                .map(recrutementMapper::toRendezVousResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Page<RendezVousResponse> getRendezVousCandidat(String candidatId,
                                                           int page, int size) {
        findById(candidatId); // vérifie l'existence
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("date").descending().and(Sort.by("heure").descending()));
        return rendezvousRepository
                .findByCandidatId(candidatId, pageable)
                .map(recrutementMapper::toRendezVousResponse);
    }

 // ══════════════════════════════════════════════════════════════════════
    //  HELPERS PRIVÉS
    // ══════════════════════════════════════════════════════════════════════

    private Candidat findById(String id) {
        return candidatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidat", "id", id));
    }

    private RendezVous findRendezVous(String rdvId, String candidatId) {
        return rendezvousRepository.findByIdAndCandidatId(rdvId, candidatId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RendezVous", "id", rdvId));
    }

    private void validateUnicite(String email, String matricule,
                                  String cin, String excludeId) {
        if (candidatRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "Un candidat existe déjà avec l'email : " + email);
        }
        if (candidatRepository.existsByMatricule(matricule)) {
            throw new ConflictException(
                    "Un candidat existe déjà avec le matricule : " + matricule);
        }
        if (cin != null && !cin.isBlank()
                && candidatRepository.existsByCin(cin)) {
            throw new ConflictException(
                    "Un candidat existe déjà avec le CIN : " + cin);
        }
    }

    /** Met à jour le statut de la candidature selon la décision d'entretien. */
    private void updateStatutCandidatureApresEvaluation(Candidat candidat,
                                                         DecisionEntretien decision) {
        switch (decision) {
            case FAVORABLE    -> candidat.setStatut(StatutCandidature.ACCEPTEE);
            case DEFAVORABLE  -> candidat.setStatut(StatutCandidature.REFUSEE);
            case RESERVE      -> candidat.setStatut(StatutCandidature.LISTE_ATTENTE);
            case DEUXIEME_TOUR -> candidat.setStatut(StatutCandidature.EN_COURS);
        }
    }

}
