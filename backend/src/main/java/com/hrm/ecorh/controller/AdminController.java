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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.PagedResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
import com.hrm.ecorh.service.PersonnelService;
@Tag(name = "Administration", description = "Gestion des Responsables RH (ADMINISTRATEUR)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/admin/responsables")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
@RequiredArgsConstructor
public class AdminController {

    private final PersonnelService personnelService;

    // ── Création ─────────────────────────────────────────────────────────────

    @Operation(summary = "Créer un compte Responsable RH")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Compte créé"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email déjà utilisé"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ResponsableRHResponse>> createResponsableRH(
            @Valid @RequestBody CreateResponsableRHRequest request,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        ResponsableRHResponse response = personnelService.createResponsableRH(
                request, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Compte Responsable RH créé avec succès", response));
    }

    // ── Activation ───────────────────────────────────────────────────────────

    @Operation(summary = "Activer un compte Responsable RH")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<ResponsableRHResponse>> activateResponsableRH(
            @Parameter(description = "ID du ResponsableRH") @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        ResponsableRHResponse response = personnelService.activateResponsableRH(
                id, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.ok(
                ApiResponse.success("Compte activé avec succès", response));
    }

    // ── Désactivation ────────────────────────────────────────────────────────

    @Operation(summary = "Désactiver un compte Responsable RH")
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<ResponsableRHResponse>> deactivateResponsableRH(
            @Parameter(description = "ID du ResponsableRH") @PathVariable String id,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpRequest) {

        ResponsableRHResponse response = personnelService.desactivateResponsableRH(
                id, user.getUsername(), getIp(httpRequest));
        return ResponseEntity.ok(
                ApiResponse.success("Compte désactivé avec succès", response));
    }

    // ── Consultation ─────────────────────────────────────────────────────────

    @Operation(summary = "Lister tous les Responsables RH (paginé)")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ResponsableRHResponse>>> getAllResponsablesRH(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        PagedResponse<ResponsableRHResponse> result =
                personnelService.getAllResponsablesRH(page, size);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "Obtenir un Responsable RH par ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResponsableRHResponse>> getResponsableRHById(
            @PathVariable String id) {
        return ResponseEntity.ok(
                ApiResponse.success(personnelService.getResponsableRHById(id)));
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private String getIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : req.getRemoteAddr();
    }


}
