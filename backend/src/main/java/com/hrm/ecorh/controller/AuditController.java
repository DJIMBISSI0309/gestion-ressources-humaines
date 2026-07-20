package com.hrm.ecorh.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hrm.ecorh.dto.response.ApiResponse;
import com.hrm.ecorh.dto.response.AuditLogResponse;
import com.hrm.ecorh.dto.response.PagedResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.mapper.ResponsableRHMapper;
import com.hrm.ecorh.repository.AuditLogRepository;


@Tag(name = "Audit", description = "Consultation du journal d'audit (ADMINISTRATEUR)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/audit")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository  auditLogRepository;
    private final ResponsableRHMapper responsableRHMapper;

    @Operation(summary = "Lister toutes les entrées d'audit (paginé, tri par date desc)")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getLogs(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditLogResponse> result = auditLogRepository
                .findAll(PageRequest.of(page, size, Sort.by("timestamp").descending()))
                .map(responsableRHMapper::toAuditResponse);

        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(result)));
    }

    @Operation(summary = "Filtrer par action (CREATE, UPDATE, ACTIVATE, …)")
    @GetMapping("/action/{action}")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getByAction(
            @PathVariable AuditAction action,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditLogResponse> result = auditLogRepository
                .findByAction(action,
                        PageRequest.of(page, size, Sort.by("timestamp").descending()))
                .map(responsableRHMapper::toAuditResponse);

        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(result)));
    }

    @Operation(summary = "Filtrer par entité cible (entityId)")
    @GetMapping("/entity/{entityId}")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getByEntity(
            @PathVariable String entityId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditLogResponse> result = auditLogRepository
                .findByEntityId(entityId,
                        PageRequest.of(page, size, Sort.by("timestamp").descending()))
                .map(responsableRHMapper::toAuditResponse);

        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(result)));
    }

    @Operation(summary = "Filtrer par auteur (email de l'utilisateur)")
    @GetMapping("/user/{email}")
    public ResponseEntity<ApiResponse<PagedResponse<AuditLogResponse>>> getByUser(
            @PathVariable String email,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditLogResponse> result = auditLogRepository
                .findByPerformedBy(email,
                        PageRequest.of(page, size, Sort.by("timestamp").descending()))
                .map(responsableRHMapper::toAuditResponse);

        return ResponseEntity.ok(ApiResponse.success(PagedResponse.of(result)));
    }
}
