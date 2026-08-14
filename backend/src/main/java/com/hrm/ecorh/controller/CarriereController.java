 package com.hrm.ecorh.controller;



import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.ObjectifRequest;
import com.hrm.ecorh.dto.request.UpdateCarriereRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.BesoinFormationResponse;
import com.hrm.ecorh.dto.response.CarriereResponse;
import com.hrm.ecorh.dto.response.CompetenceResponse;
import com.hrm.ecorh.dto.response.MobiliteResponse;
import com.hrm.ecorh.dto.response.ObjectifResponse;
import com.hrm.ecorh.entities.StatutBesoin;
import com.hrm.ecorh.entities.StatutObjectif;
import com.hrm.ecorh.service.CarriereService;

/**
 * Contrôleur REST du module Gestion des Carrières.
 *
 * <p>Base URL : {@code /carrieres}
 * <p>Toutes les routes requièrent le rôle {@code RESPONSABLE_RH}
 * (ou {@code ADMINISTRATEUR} pour les GETs).
 */
@Tag(name = "Gestion des Carrières",
     description = "Compétences, besoins de formation, mobilités, objectifs et plan de carrière")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/carrieres")
@RequiredArgsConstructor
public class CarriereController {

    private final CarriereService carriereService;

    // ── Utilitaire : extrait l'email du principal connecté ─────────────────
    private String email(UserDetails user) { return user.getUsername(); }

    // ══════════════════════════════════════════════════════════════════════
    //  VUE GLOBALE
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "Obtenir la carrière complète d'un employé")
    @GetMapping("/employe/{employeId}")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<CarriereResponse>> getByEmploye(
            @PathVariable String employeId) {
        return ResponseEntity.ok(
                ApiResponse.success(carriereService.getCarriereByEmployeId(employeId)));
    }

    @Operation(summary = "Initialiser la carrière d'un employé (si inexistante)")
    @PostMapping("/employe/{employeId}/init")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CarriereResponse>> initCarriere(
            @PathVariable String employeId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        carriereService.initCarriere(employeId, email(user), httpReq)));
    }

    @Operation(summary = "US-5 — Modifier la carrière d'un employé (poste actuel / chemin de progression)")
    @PutMapping("/employe/{employeId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CarriereResponse>> updateCarriere(
            @PathVariable String employeId,
            @Valid @RequestBody UpdateCarriereRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.updateCarriere(employeId, req, email(user), httpReq)));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-1 : COMPÉTENCES
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "US-1 — Ajouter une compétence à un employé")
    @PostMapping("/employe/{employeId}/competences")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CompetenceResponse>> addCompetence(
            @PathVariable String employeId,
            @Valid @RequestBody CompetenceRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        carriereService.addCompetence(employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Lister les compétences d'un employé (paginé)")
    @GetMapping("/employe/{employeId}/competences")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<CompetenceResponse>>> getCompetences(
            @PathVariable String employeId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.getCompetences(employeId, page, size)));
    }

    @Operation(summary = "Modifier une compétence")
    @PutMapping("/employe/{employeId}/competences/{competenceId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<CompetenceResponse>> updateCompetence(
            @PathVariable String employeId,
            @PathVariable String competenceId,
            @Valid @RequestBody CompetenceRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.updateCompetence(
                        employeId, competenceId, req, email(user), httpReq)));
    }

    @Operation(summary = "Supprimer une compétence")
    @DeleteMapping("/employe/{employeId}/competences/{competenceId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<Void>> deleteCompetence(
            @PathVariable String employeId,
            @PathVariable String competenceId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        carriereService.deleteCompetence(employeId, competenceId, email(user), httpReq);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-2 : BESOINS DE FORMATION
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "US-2 — Ajouter un besoin de formation")
    @PostMapping("/employe/{employeId}/besoins-formation")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<BesoinFormationResponse>> addBesoin(
            @PathVariable String employeId,
            @Valid @RequestBody BesoinFormationRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        carriereService.addBesoinFormation(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Lister les besoins de formation (filtre statut optionnel)")
    @GetMapping("/employe/{employeId}/besoins-formation")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<BesoinFormationResponse>>> getBesoins(
            @PathVariable String employeId,
            @Parameter(description = "Filtrer par statut")
            @RequestParam(required = false) StatutBesoin statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.getBesoinsFormation(employeId, statut, page, size)));
    }

    @Operation(summary = "Mettre à jour un besoin de formation (ex : changer le statut)")
    @PutMapping("/employe/{employeId}/besoins-formation/{besoinId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<BesoinFormationResponse>> updateBesoin(
            @PathVariable String employeId,
            @PathVariable String besoinId,
            @Valid @RequestBody BesoinFormationRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.updateBesoinFormation(
                        employeId, besoinId, req, email(user), httpReq)));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-3 : MOBILITÉS INTERNES
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "US-3 — Enregistrer une mobilité interne")
    @PostMapping("/employe/{employeId}/mobilites")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<MobiliteResponse>> addMobilite(
            @PathVariable String employeId,
            @Valid @RequestBody MobiliteRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        carriereService.addMobilite(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Historique des mobilités d'un employé (ordre chronologique inverse)")
    @GetMapping("/employe/{employeId}/mobilites")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<MobiliteResponse>>> getMobilites(
            @PathVariable String employeId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.getMobilites(employeId, page, size)));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  US-4 : OBJECTIFS (plan de carrière)
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "US-4 — Ajouter un objectif au plan de carrière")
    @PostMapping("/employe/{employeId}/objectifs")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<ObjectifResponse>> addObjectif(
            @PathVariable String employeId,
            @Valid @RequestBody ObjectifRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        carriereService.addObjectif(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Lister les objectifs (filtre statut optionnel)")
    @GetMapping("/employe/{employeId}/objectifs")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<ObjectifResponse>>> getObjectifs(
            @PathVariable String employeId,
            @RequestParam(required = false) StatutObjectif statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.getObjectifs(employeId, statut, page, size)));
    }

    @Operation(summary = "Mettre à jour un objectif (statut, échéance…)")
    @PutMapping("/employe/{employeId}/objectifs/{objectifId}")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<ObjectifResponse>> updateObjectif(
            @PathVariable String employeId,
            @PathVariable String objectifId,
            @Valid @RequestBody ObjectifRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                carriereService.updateObjectif(
                        employeId, objectifId, req, email(user), httpReq)));
    }
 }
