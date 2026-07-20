package com.hrm.ecorh.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrm.ecorh.dto.request.DecisionDemandeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeSearchRequest;
import com.hrm.ecorh.dto.request.JourFerieRequest;
import com.hrm.ecorh.dto.request.UpdateDemandeCongeRequest;
import com.hrm.ecorh.dto.response.CongeResponse;
import com.hrm.ecorh.dto.response.DemandeCongeResponse;
import com.hrm.ecorh.dto.response.JourFerieResponse;
import com.hrm.ecorh.dto.response.SoldeCongeResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.Conge;
import com.hrm.ecorh.entities.DemandeConge;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.entities.JourFerie;
import com.hrm.ecorh.entities.ResponsableRH;
import com.hrm.ecorh.entities.TypeConge;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.CongeMapper;
import com.hrm.ecorh.repository.CongeRepository;
import com.hrm.ecorh.repository.DemandeCongeRepository;
import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.repository.JourFerieRepository;
import com.hrm.ecorh.repository.ResponsableRHRepository;
import com.hrm.ecorh.service.AuditLogService;
import com.hrm.ecorh.service.CongeService;
import com.hrm.ecorh.specification.DemandeCongeSpecification;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CongeServiceImpl implements CongeService{
   private static final int DROIT_ANNUEL_JOURS = 30; // paramétrable
     private final DemandeCongeRepository demandeRepository;
    private final CongeRepository        congeRepository;
    private final JourFerieRepository    jourFerieRepository;
    private final EmployeRepository      employeRepository;
    private final ResponsableRHRepository responsableRHRepository;

    private final CongeMapper    congeMapper;
    private final AuditLogService auditLogService;

 //  US-1 (RH) : Ajouter un jour férié

  public JourFerieResponse addJourFerie(JourFerieRequest req,
                                           String performedBy,
                                           HttpServletRequest httpReq) {
        if (jourFerieRepository.existsByDateAndLibelle(req.getDate(), req.getLibelle())) {
            throw new ConflictException(
                    "Un jour férié \"" + req.getLibelle()
                    + "\" existe déjà à la date " + req.getDate());
        }
         JourFerie jf = congeMapper.toJourFerieEntity(req);
        // Calcul automatique du jour de la semaine
        if (jf.getJour() == null || jf.getJour().isBlank()) {
            jf.setJour(req.getDate()
                    .getDayOfWeek()
                    .getDisplayName(TextStyle.FULL, Locale.FRENCH));
        }

            JourFerie saved = jourFerieRepository.save(jf);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "JourFerie", saved.getId(),
                "Ajout jour férié : " + saved.getLibelle()
                + " le " + saved.getDate(), httpReq);

        log.info("Jour férié ajouté : {} le {} par {}",
                saved.getLibelle(), saved.getDate(), performedBy);
        return congeMapper.toJourFerieResponse(saved);
    }

       public JourFerieResponse updateJourFerie(String id, JourFerieRequest req,
                                              String performedBy,
                                              HttpServletRequest httpReq) {
        JourFerie jf = findJourFerie(id);
        congeMapper.updateJourFerieFromRequest(req, jf);
        JourFerie saved = jourFerieRepository.save(jf);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "JourFerie", id,
                "Mise à jour jour férié : " + saved.getLibelle(), httpReq);

        return congeMapper.toJourFerieResponse(saved);
    }

     public void deleteJourFerie(String id, String performedBy,
                                 HttpServletRequest httpReq) {
        JourFerie jf = findJourFerie(id);
        jourFerieRepository.delete(jf);

        auditLogService.log(performedBy, AuditAction.DELETE,
                "JourFerie", id,
                "Suppression jour férié : " + jf.getLibelle(), httpReq);
    }

     //  US-2 (RH) : Valider ou refuser une demande de congé
     
     public DemandeCongeResponse traiterDemande(String demandeId,
                                                DecisionDemandeRequest req,
                                                String performedBy,
                                                HttpServletRequest httpReq) {
        // Seuls APPROUVE et REFUSE sont des décisions valides
        if (req.getDecision() != EtatConge.APPROUVE
                && req.getDecision() != EtatConge.REFUSE) {
            throw new BadRequestException(
                    "La décision doit être APPROUVE ou REFUSE");
        }

        DemandeConge demande = findDemandeById(demandeId);

        if (demande.getEtatConge() != EtatConge.EN_ATTENTE) {
            throw new BadRequestException(
                    "Cette demande a déjà été traitée (état : "
                    + demande.getEtatConge() + ")");
        }

        // Recherche du Responsable RH par email
        ResponsableRH rh = responsableRHRepository.findByEmail(performedBy)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ResponsableRH", "email", performedBy));

        demande.setEtatConge(req.getDecision());
        demande.setCommentaireRH(req.getCommentaireRH());
        demande.setResponsableRH(rh);
        demande.setDateTraitement(LocalDateTime.now());

        // Si approuvé → créer le congé correspondant
        if (req.getDecision() == EtatConge.APPROUVE) {
            creerCongeDepuisDemande(demande);
        }

        DemandeConge saved = demandeRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeConge", demandeId,
                "Décision : " + req.getDecision()
                + " pour " + demande.getEmploye().getMatricule(), httpReq);

        log.info("Demande {} → {} par {}",
                demandeId, req.getDecision(), performedBy);
        return congeMapper.toDemandeResponse(saved);
    }

        //  US-3 (RH) : Ajouter une demande de congé pour un employé

       public DemandeCongeResponse createDemandeForEmploye(
            String employeId,
            DemandeCongeRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        Employe employe = findEmploye(employeId);
        validerPeriode(req.getDateDebut(), req.getDateFin());
        verifierChevauchement(employeId, req.getDateDebut(),
                req.getDateFin(), "NO_ID");

        DemandeConge demande = congeMapper.toDemandeEntity(req);
        demande.setEmploye(employe);
        demande.setNombreJours(
                calculerJoursOuvres(req.getDateDebut(), req.getDateFin()));

        DemandeConge saved = demandeRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "DemandeConge", saved.getId(),
                "Demande créée par RH pour " + employe.getMatricule()
                + " du " + req.getDateDebut() + " au " + req.getDateFin(), httpReq);

        log.info("Demande congé créée pour {} par {}",
                employe.getMatricule(), performedBy);
        return congeMapper.toDemandeResponse(saved);
    }

 //  US-4 (RH) : Modifier une demande de congé

public DemandeCongeResponse updateDemande(String demandeId,
                                               UpdateDemandeCongeRequest req,
                                               String performedBy,
                                               HttpServletRequest httpReq) {
        DemandeConge demande = findDemandeById(demandeId);

        if (demande.getEtatConge() != EtatConge.EN_ATTENTE) {
            throw new BadRequestException(
                    "Seules les demandes EN_ATTENTE peuvent être modifiées");
        }

        LocalDate debut = req.getDateDebut() != null
                ? req.getDateDebut() : demande.getDateDebut();
        LocalDate fin   = req.getDateFin()   != null
                ? req.getDateFin()   : demande.getDateFin();

        validerPeriode(debut, fin);
        verifierChevauchement(demande.getEmploye().getId(),
                debut, fin, demandeId);

        congeMapper.updateDemandeFromRequest(req, demande);
        demande.setNombreJours(calculerJoursOuvres(debut, fin));
        DemandeConge saved = demandeRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeConge", demandeId,
                "Modification demande pour "
                + demande.getEmploye().getMatricule(), httpReq);

        return congeMapper.toDemandeResponse(saved);
    }

    //  US-5 (RH) : Supprimer une demande de congé

    public void deleteDemande(String demandeId, String performedBy,
                               HttpServletRequest httpReq) {
        DemandeConge demande = findDemandeById(demandeId);

        if (demande.getEtatConge() == EtatConge.APPROUVE) {
            throw new BadRequestException(
                    "Impossible de supprimer une demande déjà approuvée. "
                    + "Annulez-la d'abord.");
        }

        demandeRepository.delete(demande);

        auditLogService.log(performedBy, AuditAction.DELETE,
                "DemandeConge", demandeId,
                "Suppression demande de "
                + demande.getEmploye().getMatricule(), httpReq);

        log.info("Demande {} supprimée par {}", demandeId, performedBy);
    }

    /** Annulation (soft-delete) d'une demande approuvée */

     public DemandeCongeResponse annulerDemande(String demandeId,
                                                String performedBy,
                                                HttpServletRequest httpReq) {
        DemandeConge demande = findDemandeById(demandeId);

        if (demande.getEtatConge() == EtatConge.ANNULE) {
            throw new BadRequestException("Cette demande est déjà annulée");
        }

        demande.setEtatConge(EtatConge.ANNULE);
        demande.setDateTraitement(LocalDateTime.now());

        // Si un Conge avait été créé, le désactiver
        congeRepository.findAll().stream()
                .filter(c -> demande.getId().equals(
                        c.getDemandeConge() != null
                                ? c.getDemandeConge().getId() : null))
                .forEach(c -> c.setIsActive(false));

        DemandeConge saved = demandeRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "DemandeConge", demandeId,
                "Annulation demande " + demande.getEmploye().getMatricule(), httpReq);

        return congeMapper.toDemandeResponse(saved);
    }

        //  US-6 (RH) : Consulter la liste des demandes

        @Transactional(readOnly = true)
    public Page<DemandeCongeResponse> searchDemandes(DemandeCongeSearchRequest req) {
        Sort sort = req.getSortDir().equalsIgnoreCase("desc")
                ? Sort.by(req.getSortBy()).descending()
                : Sort.by(req.getSortBy()).ascending();
        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), sort);

        return demandeRepository
                .findAll(DemandeCongeSpecification.build(req), pageable)
                .map(congeMapper::toDemandeResponse);
    }

    @Transactional(readOnly = true)
    public Page<DemandeCongeResponse> getDemandesEnAttente(int page, int size) {
        return demandeRepository
                .findByEtatCongeOrderByCreatedAtAsc(
                        EtatConge.EN_ATTENTE,
                        PageRequest.of(page, size))
                .map(congeMapper::toDemandeResponse);
    }

     //  US-7 (Employé) : Consulter les jours fériés

     @Transactional(readOnly = true)
    public List<JourFerieResponse> getJoursFeries(String annee) {
        return jourFerieRepository
                .findByAnneeOrderByDateAsc(annee)
                .stream()
                .map(congeMapper::toJourFerieResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<JourFerieResponse> getJoursFeriesPagine(String annee,
                                                          int page, int size) {
        return jourFerieRepository
                .findByAnnee(annee,
                        PageRequest.of(page, size, Sort.by("date").ascending()))
                .map(congeMapper::toJourFerieResponse);
    }

        //  US-8 (Employé) : Consulter l'état de ses demandes


        @Transactional(readOnly = true)
    public Page<DemandeCongeResponse> getMesDemandes(String employeId,
                                                      EtatConge etat,
                                                      int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        Page<DemandeConge> result = (etat != null)
                ? demandeRepository.findByEmployeIdAndEtatConge(
                        employeId, etat, pageable)
                : demandeRepository.findByEmployeId(employeId, pageable);

        return result.map(congeMapper::toDemandeResponse);
    }

    @Transactional(readOnly = true)
    public SoldeCongeResponse getSolde(String employeId) {
        Employe employe = findEmploye(employeId);
        int annee = LocalDate.now().getYear();

        int utilises   = demandeRepository.sumJoursApprouves(employeId, annee);
        int enAttente  = demandeRepository.sumJoursEnAttente(employeId);
        int restants   = DROIT_ANNUEL_JOURS - utilises;

        return SoldeCongeResponse.builder()
                .employeId(employeId)
                .employeMatricule(employe.getMatricule())
                .employeNomComplet(employe.getPrenom() + " " + employe.getNom())
                .annee(String.valueOf(annee))
                .totalJoursAnnuels(DROIT_ANNUEL_JOURS)
                .joursDejaUtilises(utilises)
                .joursEnAttente(enAttente)
                .joursRestants(Math.max(restants, 0))
                .build();
    }

     //  US-9 (Employé) : Soumettre une demande de congé

      public DemandeCongeResponse soumettreDemandeEmploye(
            String employeId,
            DemandeCongeRequest req,
            String performedBy,
            HttpServletRequest httpReq) {

        Employe employe = findEmploye(employeId);
        validerPeriode(req.getDateDebut(), req.getDateFin());
        verifierChevauchement(employeId, req.getDateDebut(),
                req.getDateFin(), "NO_ID");

        int joursOuvres = calculerJoursOuvres(req.getDateDebut(), req.getDateFin());

        // Vérification solde (seulement pour les congés annuels)
        if (req.getTypeConge() == TypeConge.ANNUEL) {
            int soldeRestant = DROIT_ANNUEL_JOURS
                    - demandeRepository.sumJoursApprouves(
                            employeId, req.getDateDebut().getYear());
            if (joursOuvres > soldeRestant) {
                throw new BadRequestException(
                        "Solde insuffisant : " + soldeRestant
                        + " jour(s) disponible(s), "
                        + joursOuvres + " demandé(s)");
            }
        }

        DemandeConge demande = congeMapper.toDemandeEntity(req);
        demande.setEmploye(employe);
        demande.setNombreJours(joursOuvres);
        DemandeConge saved = demandeRepository.save(demande);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "DemandeConge", saved.getId(),
                "Demande employé " + employe.getMatricule()
                + " : " + joursOuvres + " jour(s) — "
                + req.getTypeConge(), httpReq);

        log.info("Demande soumise par {} : {} jours de {} à {}",
                employe.getMatricule(), joursOuvres,
                req.getDateDebut(), req.getDateFin());
        return congeMapper.toDemandeResponse(saved);
    }

 
    //  LECTURE COMMUNE

     @Transactional(readOnly = true)
    public DemandeCongeResponse getDemandeById(String id) {
        return congeMapper.toDemandeResponse(findDemandeById(id));
    }

    @Transactional(readOnly = true)
    public Page<CongeResponse> getCongesEmploye(String employeId,
                                                 int page, int size) {
        return congeRepository
                .findByEmployeId(employeId,
                        PageRequest.of(page, size,
                                Sort.by("dateDebut").descending()))
                .map(congeMapper::toCongeResponse);
    }

     //  HELPERS PRIVÉS

     /**
     * Calcule les jours ouvrés (lundi-vendredi, hors jours fériés)
     * entre deux dates incluses.
     */
    public int calculerJoursOuvres(LocalDate debut, LocalDate fin) {
        List<LocalDate> feriesDates = jourFerierDates(debut, fin);
        int count = 0;
        LocalDate cur = debut;
        while (!cur.isAfter(fin)) {
            DayOfWeek dow = cur.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY
                    && dow != DayOfWeek.SUNDAY
                    && !feriesDates.contains(cur)) {
                count++;
            }
            cur = cur.plusDays(1);
        }
        return count;
    }

    private List<LocalDate> jourFerierDates(LocalDate debut, LocalDate fin) {
        return jourFerieRepository.findByDateBetween(debut, fin)
                .stream().map(JourFerie::getDate).toList();
    }

    private void validerPeriode(LocalDate debut, LocalDate fin) {
        if (debut.isAfter(fin)) {
            throw new BadRequestException(
                    "La date de début doit être antérieure à la date de fin");
        }
    }

    private void verifierChevauchement(String employeId,
                                        LocalDate debut,
                                        LocalDate fin,
                                        String excludeId) {
        if (demandeRepository.existsChevauchement(
                employeId, debut, fin, excludeId)) {
            throw new ConflictException(
                    "Une demande de congé existe déjà sur cette période"
                    + " (du " + debut + " au " + fin + ")");
        }
    }

    private void creerCongeDepuisDemande(DemandeConge demande) {
        Conge conge = Conge.builder()
                .employe(demande.getEmploye())
                .demandeConge(demande)
                .dateDebut(demande.getDateDebut())
                .dateFin(demande.getDateFin())
                .nombreJours(demande.getNombreJours())
                .typeConge(demande.getTypeConge())
                .etatConge(EtatConge.APPROUVE)
                .motif(demande.getMotif())
                .isActive(true)
                .build();
        congeRepository.save(conge);
        log.info("Congé créé depuis demande {} pour {}",
                demande.getId(), demande.getEmploye().getMatricule());
    }

    private DemandeConge findDemandeById(String id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DemandeConge", "id", id));
    }

    private Employe findEmploye(String id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employe", "id", id));
    }

    private JourFerie findJourFerie(String id) {
        return jourFerieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "JourFerie", "id", id));
    }

}
