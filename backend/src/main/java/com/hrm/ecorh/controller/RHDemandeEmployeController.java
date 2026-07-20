package com.hrm.ecorh.controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.request.DecisionDemandeEmployeRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.DemandeCompetenceResponse;
import com.hrm.ecorh.dto.response.DemandeFormationResponse;
import com.hrm.ecorh.dto.response.DemandeMobiliteResponse;
import com.hrm.ecorh.entities.StatutDemande;
import com.hrm.ecorh.service.impl.EmployeServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "RH — Demandes Employés",
     description = "Validation des demandes de formation, mobilité et compétence")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/rh/demandes-employes")
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
@RequiredArgsConstructor
public class RHDemandeEmployeController {

    private final EmployeServiceImpl employeService;

    private String email(UserDetails u) { return u.getUsername(); }

    // ══════════════════════════════════════════════════════════════════════
    //  FORMATION
    // ══════════════════════════════════════════════════════════════════════

    @Operation(summary = "Toutes les demandes de formation (filtre statut optionnel)")
    @GetMapping("/formation")
    public ResponseEntity<ApiResponse<Page<DemandeFormationResponse>>> getAllFormations(
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getAllDemandesFormation(statut, page, size)));
    }

    @Operation(summary = "Approuver ou refuser une demande de formation")
    @PatchMapping("/formation/{id}/decision")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeFormationResponse>> traiterFormation(
            @PathVariable String id,
            @Valid @RequestBody DecisionDemandeEmployeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.traiterDemandeFormation(
                        id, req, email(user), httpReq)));
    }

    //----------------------------------------------------------
    //  MOBILITE
    //----------------------------------------------------------
    @Operation(summary = "Toutes les demandes de mobilité")
    @GetMapping("/mobilite")
    public ResponseEntity<ApiResponse<Page<DemandeMobiliteResponse>>> getAllMobilites(
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getAllDemandeMobilite(statut, page, size)));
    }

    @Operation(summary = "Approuver ou refuser une demande de mobilité")
    @PatchMapping("/mobilite/{id}/decision")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeMobiliteResponse>> traiterMobilite(
            @PathVariable String id,
            @Valid @RequestBody DecisionDemandeEmployeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.traiterDemandeMobilite(
                        id, req, email(user), httpReq)));
    }

    // --------------------------------------------------------------------
    //  COMPETENCE
    // ----------------------------------------------------------------

    @Operation(summary = "Toutes les demandes de compétence")
    @GetMapping("/competence")
    public ResponseEntity<ApiResponse<Page<DemandeCompetenceResponse>>> getAllCompetences(
            @RequestParam(required = false) StatutDemande statut,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.getAllDemandesCompetence(statut, page, size)));
    }

    @Operation(summary = "Approuver ou refuser une demande de compétence")
    @PatchMapping("/competence/{id}/decision")
    @PreAuthorize("hasRole('RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<DemandeCompetenceResponse>> traiterCompetence(
            @PathVariable String id,
            @Valid @RequestBody DecisionDemandeEmployeRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.traiterDemandeCompetence(
                        id, req, email(user), httpReq)));
    }
}
