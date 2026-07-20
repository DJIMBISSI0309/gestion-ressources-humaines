package com.hrm.ecorh.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hrm.ecorh.dto.request.DemandeCompetenceRequest;
import com.hrm.ecorh.dto.request.DemandeFormationRequest;
import com.hrm.ecorh.dto.request.DemandeMobiliteRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.DemandeCompetenceResponse;
import com.hrm.ecorh.dto.response.DemandeFormationResponse;
import com.hrm.ecorh.dto.response.DemandeMobiliteResponse;
import com.hrm.ecorh.entities.StatutDemande;
import com.hrm.ecorh.service.impl.EmployeServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@Tag(name = "Employé — Demandes",
     description = "Demandes de formation (US-7), mobilité (US-11), compétence (US-12)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/employes/{employeId}/demandes")
@RequiredArgsConstructor
public class EmployeDemandeController {

    private final EmployeServiceImpl employeService;

    private String email(UserDetails u) { return u.getUsername(); }

    // ---------------------------------------------------------------
    //  US-7 : Demandes de formation
    //------------------------------------------------------------------

    @Operation(summary = "US-7 — Soumettre une demande de formation")
    @PostMapping("/formation")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeFormationResponse>> soumettreFormation(
            @PathVariable String employeId,
            @Valid @RequestBody DemandeFormationRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        employeService.soumettreDemandeFormation(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Mes demandes de formation (filtre statut optionnel)")
    @GetMapping("/formation")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeFormationResponse>>> getMesFormations(
            @PathVariable String employeId,
            @Parameter(description = "Filtrer par statut")
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getMesDemandesFormation(
                        employeId, statut, page, size)));
    }

    @Operation(summary = "Annuler une demande de formation (EN_ATTENTE uniquement)")
    @PatchMapping("/formation/{demandeId}/annuler")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeFormationResponse>> annulerFormation(
            @PathVariable String employeId,
            @PathVariable String demandeId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.annulerDemandeFormation(
                        employeId, demandeId, email(user), httpReq)));
    }

    // -----------------------------------------------------------------------
    //  US-11 : Demandes de mobilité
    //--------------------------------------------------------------------

    @Operation(summary = "US-11 — Soumettre une demande de mobilité interne")
    @PostMapping("/mobilite")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeMobiliteResponse>> soumettreMobilite(
            @PathVariable String employeId,
            @Valid @RequestBody DemandeMobiliteRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        employeService.soumettreDemandeMobilite(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Mes demandes de mobilité")
    @GetMapping("/mobilite")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeMobiliteResponse>>> getMesMobilites(
            @PathVariable String employeId,
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getMesDemandeMobilite(
                        employeId, statut, page, size)));
    }

    @Operation(summary = "Annuler une demande de mobilité")
    @PatchMapping("/mobilite/{demandeId}/annuler")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeMobiliteResponse>> annulerMobilite(
            @PathVariable String employeId,
            @PathVariable String demandeId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.annulerDemandeMobilite(
                        employeId, demandeId, email(user), httpReq)));
    }

    //---------------------------------------------------------------------
    //  US-12 : Demandes de compétence
    // -------------------------------------------------------------------

    @Operation(summary = "US-12 — Soumettre une demande de compétence")
    @PostMapping("/competence")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeCompetenceResponse>> soumettreCompetence(
            @PathVariable String employeId,
            @Valid @RequestBody DemandeCompetenceRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        employeService.soumettreDemandeCompetence(
                                employeId, req, email(user), httpReq)));
    }

    @Operation(summary = "Mes demandes de compétence")
    @GetMapping("/competence")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<Page<DemandeCompetenceResponse>>> getMesCompetences(
            @PathVariable String employeId,
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getMesDemandesCompetence(
                        employeId, statut, page, size)));
    }

    @Operation(summary = "Annuler une demande de compétence")
    @PatchMapping("/competence/{demandeId}/annuler")
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeCompetenceResponse>> annulerCompetence(
            @PathVariable String employeId,
            @PathVariable String demandeId,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.annulerDemandeCompetence(
                        employeId, demandeId, email(user), httpReq)));
    }
}

