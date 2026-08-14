package com.hrm.ecorh.controller;

import io.swagger.v3.oas.annotations.Operation;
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

import com.hrm.ecorh.dto.request.DecisionDemandeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeSearchRequest;
import com.hrm.ecorh.dto.request.JourFerieRequest;
import com.hrm.ecorh.dto.request.UpdateDemandeCongeRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.CongeResponse;
import com.hrm.ecorh.dto.response.DemandeCongeResponse;
import com.hrm.ecorh.dto.response.JourFerieResponse;
import com.hrm.ecorh.service.impl.CongeServiceImpl;

/**
 * Contrôleur RH — Gestion des congés.
 * Base URL : {@code /rh/conges}
 * Accès réservé au rôle {@code RESPONSABLE_RH}.
 */
@Tag(name = "RH — Gestion des Congés",
     description = "Jours fériés, demandes de congé, validation (RESPONSABLE_RH)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/rh/conges")
@PreAuthorize("hasRole('RESPONSABLE_RH')")
@RequiredArgsConstructor
public class RHCongeController {

    private final CongeServiceImpl congeService;

    private String email(UserDetails u) { return u.getUsername(); }

    // ── US-1 : Jours fériés ────────────────────────────────────────────────

    @Operation(summary = "US-1 — Ajouter un jour férié")
    @PostMapping("/jours-feries")
    public ResponseEntity<ApiResponse<JourFerieResponse>> addJourFerie(
            @Valid @RequestBody JourFerieRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        congeService.addJourFerie(req, email(user), httpReq)));
    }

    @Operation(summary = "Modifier un jour férié")
    @PutMapping("/jours-feries/{id}")
    public ResponseEntity<ApiResponse<JourFerieResponse>> updateJourFerie(
            @PathVariable String id,
            @Valid @RequestBody JourFerieRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.updateJourFerie(id, req, email(user), httpReq)));
    }

    @Operation(summary = "Supprimer un jour férié")
    @DeleteMapping("/jours-feries/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJourFerie(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        congeService.deleteJourFerie(id, email(user), httpReq);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Lister les jours fériés (RH — gestion)")
    @GetMapping("/jours-feries")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<JourFerieResponse>>> getJoursFeries(
            @RequestParam(defaultValue = "2026") String annee,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.getJoursFeriesPagine(annee, page, size)));
    }

    // ── US-2 : Valider / refuser une demande ──────────────────────────────

    @Operation(summary = "US-2 — Valider ou refuser une demande de congé")
    @PatchMapping("/demandes/{id}/decision")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> traiterDemande(
            @PathVariable String id,
            @Valid @RequestBody DecisionDemandeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.traiterDemande(id, req, email(user), httpReq)));
    }

    // ── US-3 : Créer une demande pour un employé ──────────────────────────

    @Operation(summary = "US-3 — Créer une demande de congé pour un employé")
    @PostMapping("/employes/{employeId}/demandes")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> createDemande(
            @PathVariable String employeId,
            @Valid @RequestBody DemandeCongeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        congeService.createDemandeForEmploye(
                                employeId, req, email(user), httpReq)));
    }

    // ── US-4 : Modifier une demande ───────────────────────────────────────

    @Operation(summary = "US-4 — Modifier une demande de congé (EN_ATTENTE seulement)")
    @PutMapping("/demandes/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> updateDemande(
            @PathVariable String id,
            @Valid @RequestBody UpdateDemandeCongeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.updateDemande(id, req, email(user), httpReq)));
    }

    // ── US-5 : Supprimer une demande ──────────────────────────────────────

    @Operation(summary = "US-5 — Supprimer une demande de congé (hors APPROUVE)")
    @DeleteMapping("/demandes/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Void>> deleteDemande(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        congeService.deleteDemande(id, email(user), httpReq);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Operation(summary = "Annuler une demande approuvée")
    @PatchMapping("/demandes/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> annulerDemande(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.annulerDemande(id, email(user), httpReq)));
    }

    // ── US-6 : Consulter la liste des demandes ────────────────────────────

    @Operation(summary = "US-6 — Liste des demandes (filtres dynamiques + pagination)")
    @GetMapping("/demandes")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeCongeResponse>>> searchDemandes(
            @ModelAttribute DemandeCongeSearchRequest req) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.searchDemandes(req)));
    }

    @Operation(summary = "Tableau de bord RH : demandes EN_ATTENTE à traiter")
    @GetMapping("/demandes/en-attente")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeCongeResponse>>> getDemandesEnAttente(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.getDemandesEnAttente(page, size)));
    }

    @Operation(summary = "Détail d'une demande de congé")
    @GetMapping("/demandes/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> getDemande(
            @PathVariable String id) {
        return ResponseEntity.ok(
                ApiResponse.success(congeService.getDemandeById(id)));
    }

    @Operation(summary = "Congés d'un employé (historique)")
    @GetMapping("/employes/{employeId}/conges")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<CongeResponse>>> getCongesEmploye(
            @PathVariable String employeId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.getCongesEmploye(employeId, page, size)));
    }
}
