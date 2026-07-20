package com.hrm.ecorh.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.request.DemandeCongeRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.CongeResponse;
import com.hrm.ecorh.dto.response.DemandeCongeResponse;
import com.hrm.ecorh.dto.response.JourFerieResponse;
import com.hrm.ecorh.dto.response.SoldeCongeResponse;
import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.service.impl.CongeServiceImpl;

/**
 * Contrôleur Employé — Self-service congés.
 * Base URL : {@code /employes/conges}
 * Accès : rôle {@code EMPLOYE} (et lecture pour RESPONSABLE_RH).
 */
@Tag(name = "Employé — Congés & Jours Fériés",
     description = "Jours fériés, solde, demandes de congé (EMPLOYE)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/employes/conges")
@RequiredArgsConstructor
public class EmployeCongeController {

    private final CongeServiceImpl congeService;

    private String email(UserDetails u) { return u.getUsername(); }

    // ── US-7 : Consulter les jours fériés ────────────────────────────────

    @Operation(summary = "US-7 — Liste des jours fériés d'une année")
    @GetMapping("/jours-feries")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<List<JourFerieResponse>>> getJoursFeries(
            @RequestParam(defaultValue = "2026") String annee) {
        return ResponseEntity.ok(
                ApiResponse.success(congeService.getJoursFeries(annee)));
    }

    // ── US-8 : Consulter l'état de ses demandes ───────────────────────────

    @Operation(summary = "US-8 — Mes demandes de congé (filtre optionnel par état)")
    @GetMapping("/{employeId}/demandes")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeCongeResponse>>> getMesDemandes(
            @PathVariable String employeId,
            @RequestParam(required = false) EtatConge etat,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.getMesDemandes(employeId, etat, page, size)));
    }

    @Operation(summary = "Mon solde de congés (jours restants, en attente…)")
    @GetMapping("/{employeId}/solde")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<SoldeCongeResponse>> getSolde(
            @PathVariable String employeId) {
        return ResponseEntity.ok(
                ApiResponse.success(congeService.getSolde(employeId)));
    }

    @Operation(summary = "Mes congés pris (historique)")
    @GetMapping("/{employeId}/conges")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<CongeResponse>>> getMesConges(
            @PathVariable String employeId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.getCongesEmploye(employeId, page, size)));
    }

    // ── US-9 : Soumettre une demande de congé ────────────────────────────

    @Operation(summary = "US-9 — Soumettre une demande de congé")
    @PostMapping("/{employeId}/demandes")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> soumettreDemande(
            @PathVariable String employeId,
            @Valid @RequestBody DemandeCongeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        congeService.soumettreDemandeEmploye(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Annuler une de mes demandes (EN_ATTENTE seulement)")
    @PatchMapping("/{employeId}/demandes/{demandeId}/annuler")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeCongeResponse>> annulerMaDemande(
            @PathVariable String employeId,
            @PathVariable String demandeId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                congeService.annulerDemande(demandeId, email(user), httpReq)));
    }
}
