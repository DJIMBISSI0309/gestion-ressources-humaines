package com.hrm.ecorh.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.request.UpdateProfilRequest;
import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.ProfilResponse;
import com.hrm.ecorh.service.impl.EmployeServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Employé — Profil",
     description = "Consultation et mise à jour du profil personnel (US-13)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/employes/{employeId}/profil")
@RequiredArgsConstructor
public class EmployeProfilController {

    private final EmployeServiceImpl employeService;

    private String email(UserDetails u) { return u.getUsername(); }

    @Operation(summary = "Consulter son profil")
    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<ProfilResponse>> getProfil(
            @PathVariable String employeId) {
        return ResponseEntity.ok(
                ApiResponse.success(employeService.getProfil(employeId)));
    }

    @Operation(summary = "US-13 — Mettre à jour ses informations personnelles")
    @PutMapping
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH')")
    public ResponseEntity<ApiResponse<ProfilResponse>> updateProfil(
            @PathVariable String employeId,
            @Valid @RequestBody UpdateProfilRequest req,
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest httpReq) {
        return ResponseEntity.ok(ApiResponse.success(
                employeService.updateProfil(employeId, req, email(user), httpReq)));

}
}