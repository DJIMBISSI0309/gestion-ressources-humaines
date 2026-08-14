package com.hrm.ecorh.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CandidatRequest;
import com.hrm.ecorh.dto.request.CandidatSearchRequest;
import com.hrm.ecorh.dto.request.FicheEntretienRequest;
import com.hrm.ecorh.dto.request.RendezVousRequest;
import com.hrm.ecorh.dto.request.UpdateCandidatRequest;
import com.hrm.ecorh.dto.request.UpdateRendezVousRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.CandidatResponse;
import com.hrm.ecorh.dto.response.CandidatSummaryResponse;
import com.hrm.ecorh.dto.response.RendezVousResponse;
import com.hrm.ecorh.service.RecrutementService;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrôleur REST du module Gestion du Recrutement.
 *
 * <p>Base URL : {@code /recrutement}
 * <ul>
 *   <li>Écriture : {@code RESPONSABLE_RH} uniquement</li>
 *   <li>Lecture  : {@code RESPONSABLE_RH} et {@code ADMINISTRATEUR}</li>
 * </ul>
 */
@Tag(name = "Gestion du Recrutement",
     description = "Candidatures, documents, entretiens et évaluations")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/recrutement")
@RequiredArgsConstructor
public class RecrutementController {

    private final RecrutementService recrutementService;

    private String email(UserDetails u) { return u.getUsername(); }

    // -----------------------------------------------------------------
    //  US-1 : CANDIDATURES
    // --------------------------------------------------------------------

    @Operation(summary = "US-1 — Créer une candidature")
    @PostMapping("/candidats")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<CandidatResponse>> createCandidat(
            @Valid @RequestBody CandidatRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        recrutementService.createCandidat(req, email(user), httpReq)));
    }

    @Operation(summary = "Modifier une candidature")
    @PutMapping("/candidats/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<CandidatResponse>> updateCandidat(
            @PathVariable String id,
            @Valid @RequestBody UpdateCandidatRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.updateCandidat(id, req, email(user), httpReq)));
    }

    @Operation(summary = "Supprimer une candidature et ses documents")
    @DeleteMapping("/candidats/{id}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<Void>> deleteCandidat(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        recrutementService.deleteCandidat(id, email(user), httpReq);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Consulter une candidature complète (avec entretiens)")
    @GetMapping("/candidats/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<CandidatResponse>> getCandidat(
            @PathVariable String id) {
        return ResponseEntity.ok(
                ApiResponse.success(recrutementService.getCandidatById(id)));
    }

    @Operation(summary = "Rechercher des candidatures (filtres dynamiques + pagination)")
    @GetMapping("/candidats")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<CandidatSummaryResponse>>> searchCandidats(
            @ModelAttribute CandidatSearchRequest req) {
        return ResponseEntity.ok(
                ApiResponse.success(recrutementService.searchCandidats(req)));
    }

    @Operation(summary = "Recherche plein-texte (nom, prénom, poste, matricule)")
    @GetMapping("/candidats/search")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<CandidatSummaryResponse>>> fullTextSearch(
            @RequestParam String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                ApiResponse.success(recrutementService.fullTextSearch(q, page, size)));
    }

    //--- Upload documents ------------------------------------------------------------

    @Operation(summary = "US-1 — Uploader le CV (PDF, max 5 MB)")
    @PostMapping(value = "/candidats/{id}/cv",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CandidatResponse>> uploadCv(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.uploadCv(id, file, email(user), httpReq)));
    }

    @Operation(summary = "US-1 — Uploader la lettre de motivation")
    @PostMapping(value = "/candidats/{id}/lettre-motivation",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CandidatResponse>> uploadLettreMotivation(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.uploadLettreMotivation(
                        id, file, email(user), httpReq)));
    }

    @Operation(summary = "US-1 — Uploader le diplôme")
    @PostMapping(value = "/candidats/{id}/diplome",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CandidatResponse>> uploadDiplome(
            @PathVariable String id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.uploadDiplome(id, file, email(user), httpReq)));
    }

    // -----------------------------------------------------------------------
    //  US-2 : ENTRETIENS — Planification
    // -----------------------------------------------------------------------

    @Operation(summary = "US-2 — Planifier un entretien pour un candidat")
    @PostMapping("/candidats/{id}/rendezvous")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<RendezVousResponse>> planifierEntretien(
            @PathVariable String id,
            @Valid @RequestBody RendezVousRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        recrutementService.planifierRendezVous(
                                id, req, email(user), httpReq)));
    }

    @Operation(summary = "Modifier un rendez-vous (report, lieu, notes…)")
    @PutMapping("/candidats/{candidatId}/rendezvous/{rdvId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<RendezVousResponse>> updateRendezVous(
            @PathVariable String candidatId,
            @PathVariable String rdvId,
            @Valid @RequestBody UpdateRendezVousRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.updateRendezVous(
                        candidatId, rdvId, req, email(user), httpReq)));
    }

    @Operation(summary = "Annuler un rendez-vous")
    @PatchMapping("/candidats/{candidatId}/rendezvous/{rdvId}/annuler")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<RendezVousResponse>> annulerRendezVous(
            @PathVariable String candidatId,
            @PathVariable String rdvId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.annulerRendezVous(
                        candidatId, rdvId, email(user), httpReq)));
    }

    @Operation(summary = "Historique des entretiens d'un candidat")
    @GetMapping("/candidats/{id}/rendezvous")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<RendezVousResponse>>> getRendezVous(
            @PathVariable String id,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.getRendezVousCandidat(id, page, size)));
    }

    // ── Planning ------------------------------------------------------------------

    @Operation(summary = "Planning du jour (tous les entretiens d'aujourd'hui)")
    @GetMapping("/planning/aujourd-hui")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<List<RendezVousResponse>>> planningDuJour() {
        return ResponseEntity.ok(
                ApiResponse.success(recrutementService.getPlanningDuJour()));
    }

    @Operation(summary = "Planning par période (de → à)")
    @GetMapping("/planning")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<List<RendezVousResponse>>> planning(
            @Parameter(description = "Date de début (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Date de fin (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(
                ApiResponse.success(recrutementService.getPlanning(from, to)));
    }

    // -------------------------------------------------------------------------------
    //  US-3 : ÉVALUATION — Fiche d'entretien
    

    @Operation(summary = "US-3 — Évaluer un candidat (remplir la fiche d'entretien)")
    @PostMapping("/candidats/{candidatId}/rendezvous/{rdvId}/evaluation")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<RendezVousResponse>> evaluerCandidat(
            @PathVariable String candidatId,
            @PathVariable String rdvId,
            @Valid @RequestBody FicheEntretienRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                recrutementService.evaluerCandidat(
                        candidatId, rdvId, req, email(user), httpReq)));
    }
}
