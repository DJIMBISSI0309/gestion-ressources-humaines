package com.hrm.ecorh.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.EmployeSearchRequest;
import com.hrm.ecorh.dto.request.UpdateEmployeRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.dto.response.PagedResponse;
import com.hrm.ecorh.service.PersonnelService;

@Tag(name = "Responsable RH", description = "Gestion des Employés (RESPONSABLE_RH)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/rh/employes")
@RequiredArgsConstructor
public class ResponsableRHController {

    private final PersonnelService personnelService;

    // ── Création ─────────────────────────────────────────────────────────────

    @Operation(summary = "Créer un compte Employé")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Employé créé"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email/matricule/CIN déjà utilisé"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINSISTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> createEmploye(
            @Valid @RequestBody CreateEmployeRequest request,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        EmployeResponse response = personnelService.createEmploye(
                request, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employé créé avec succès", response));
    }

    // ── Activation / Désactivation ───────────────────────────────────────────

    @Operation(summary = "Activer un compte Employé")
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINSTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> activateEmploye(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        return ResponseEntity.ok(ApiResponse.success(
                "Compte activé avec succès",
                personnelService.activateEmploye(id, user.getUsername(), getIp(httpRequest))));
    }

    @Operation(summary = "Désactiver un compte Employé")
    @PatchMapping("/{id}/desactivate")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> desactivateEmploye(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        return ResponseEntity.ok(ApiResponse.success(
                "Compte désactivé avec succès",
                personnelService.desactivateEmploye(id, user.getUsername(), getIp(httpRequest))));
    }

    // ── Mise à jour ──────────────────────────────────────────────────────────

    @Operation(summary = "Modifier un compte Employé")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINSTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> updateEmploye(
            @PathVariable String id,
            @Valid @RequestBody UpdateEmployeRequest request,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        EmployeResponse response = personnelService.updateEmploye(
                id, request, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.success("Employé mis à jour avec succès", response));
    }

    // ── Upload photo ──────────────────────────────────────────────────────────

    @Operation(
        summary = "Uploader la photo d'un employé",
        description = "Formats acceptés : JPEG, PNG, WEBP. Taille max : 5 Mo."
    )
    @PostMapping(value = "/{id}/photo",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> uploadPhoto(
            @PathVariable String id,
            @RequestParam("photo") MultipartFile photo,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        EmployeResponse response = personnelService.uploadPhoto(
                id, photo, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.ok(ApiResponse.success("Photo uploadée avec succès", response));
    }

    // ── Lecture & Recherche ──────────────────────────────────────────────────

    @Operation(summary = "Obtenir un employé par ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> getEmployeById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                ApiResponse.success(personnelService.getEmployeById(id)));
    }

    @Operation(summary = "Obtenir un employé par matricule")
    @GetMapping("/matricule/{matricule}")
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<EmployeResponse>> getEmployeByMatricule(
            @Parameter(description = "Matricule de l'employé") @PathVariable String matricule) {
        return ResponseEntity.ok(
                ApiResponse.success(personnelService.getEmployeByMatricule(matricule)));
    }

    @Operation(
        summary = "Recherche dynamique d'employés",
        description = """
            Filtre par : nom, prenom, matricule, post, cin, isActive, dateNaissanceFrom/To.
            Tous les filtres sont optionnels et combinables.
            Supporte la pagination et le tri.
            """
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeResponse>>> searchEmployes(
            @ModelAttribute EmployeSearchRequest searchRequest) {

        return ResponseEntity.ok(
                ApiResponse.success(personnelService.searchEmployes(searchRequest)));
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private String getIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : req.getRemoteAddr();
    }
}
