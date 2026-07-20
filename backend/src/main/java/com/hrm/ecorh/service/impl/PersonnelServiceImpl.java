package com.hrm.ecorh.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.request.EmployeSearchRequest;
import com.hrm.ecorh.dto.request.UpdateEmployeRequest;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.dto.response.PagedResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.ResponsableRH;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.EmployeMapper;
import com.hrm.ecorh.mapper.ResponsableRHMapper;

import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.repository.ResponsableRHRepository;
import com.hrm.ecorh.repository.UserRepository;
import com.hrm.ecorh.service.AuditLogService;
import com.hrm.ecorh.service.FileStorageService;
import com.hrm.ecorh.service.PersonnelService;
import com.hrm.ecorh.specification.EmployeSpecification;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PersonnelServiceImpl implements PersonnelService{

    private final ResponsableRHRepository  responsableRHRepository;
    private final EmployeRepository        employeRepository;
    private final UserRepository           userRepository;

    private final PasswordEncoder          passwordEncoder;
    private final EmployeMapper            employeMapper;
    private final ResponsableRHMapper      responsableRHMapper;
    private final FileStorageService       fileStorageService;
    private final AuditLogService          auditLogService;

    // ════════════════════════════════════════════════════════════════════════
    //  RESPONSABLE RH  (géré par l'Administrateur)
    // ════════════════════════════════════════════════════════════════════════

    /** US-1 : Administrateur crée un compte ResponsableRH */
    @Override
    public ResponsableRHResponse createResponsableRH(CreateResponsableRHRequest request,
                                                     String performedBy, String ip) {
        checkEmailUnique(request.getEmail());

        ResponsableRH rh = responsableRHMapper.toEntity(request);
        rh.setPassword(passwordEncoder.encode(request.getPassword()));
        rh = responsableRHRepository.save(rh);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "ResponsableRH", rh.getId(),
                "Création du compte RH : " + rh.getEmail(), ip);
        log.info("[ADMIN] Nouveau ResponsableRH créé : {}", rh.getEmail());

        return responsableRHMapper.toResponse(rh);
    }

    /** US-2 : Administrateur active un compte ResponsableRH */
    @Override
    public ResponsableRHResponse activateResponsableRH(String id, String performedBy, String ip) {
        ResponsableRH rh = findResponsableRHById(id);
        if (Boolean.TRUE.equals(rh.getIsActive())) {
            throw new BadRequestException("Ce compte ResponsableRH est déjà actif");
        }
        rh.setIsActive(true);
        rh = responsableRHRepository.save(rh);

        auditLogService.log(performedBy, AuditAction.ACTIVATE,
                "ResponsableRH", id, "Activation du compte : " + rh.getEmail(), ip);
        return responsableRHMapper.toResponse(rh);
    }

    /** US-3 : Administrateur désactive un compte ResponsableRH */
    @Override
    public ResponsableRHResponse desactivateResponsableRH(String id, String performedBy, String ip) {
        ResponsableRH rh = findResponsableRHById(id);
        if (Boolean.FALSE.equals(rh.getIsActive())) {
            throw new BadRequestException("Ce compte ResponsableRH est déjà désactivé");
        }
        rh.setIsActive(false);
        rh = responsableRHRepository.save(rh);

        auditLogService.log(performedBy, AuditAction.DEACTIVATE,
                "ResponsableRH", id, "Désactivation du compte : " + rh.getEmail(), ip);
        return responsableRHMapper.toResponse(rh);
    }

    @Transactional(readOnly = true)
    @Override
    public PagedResponse<ResponsableRHResponse> getAllResponsablesRH(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        Page<ResponsableRHResponse> result = responsableRHRepository
                .findAll(pageable)
                .map(responsableRHMapper::toResponse);
        return PagedResponse.of(result);
    }

    @Transactional(readOnly = true)
    @Override
    public ResponsableRHResponse getResponsableRHById(String id) {
        return responsableRHMapper.toResponse(findResponsableRHById(id));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  EMPLOYE  (géré par le Responsable RH)
    // ════════════════════════════════════════════════════════════════════════

    /** US-4 : Responsable RH crée un compte Employé */
    @Override
    public EmployeResponse createEmploye(CreateEmployeRequest request,
                                         String performedBy, String ip) {
        checkEmailUnique(request.getEmail());
        if (employeRepository.existsByMatricule(request.getMatricule())) {
            throw new ConflictException("Le matricule '" + request.getMatricule() + "' est déjà utilisé");
        }
        if (request.getCin() != null && employeRepository.existsByCin(request.getCin())) {
            throw new ConflictException("Le CIN '" + request.getCin() + "' est déjà enregistré");
        }

        Employe employe = employeMapper.toEntity(request);
        employe.setPassword(passwordEncoder.encode(request.getPassword()));
        employe = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.CREATE,
                "Employe", employe.getId(),
                "Création de l'employé : " + employe.getMatricule() + " — " + employe.getNom(), ip);
        log.info("[RH] Nouvel employé créé : {}", employe.getMatricule());

        return employeMapper.toResponse(employe);
    }

    /** US-5 : Responsable RH active un compte Employé */
    @Override
    public EmployeResponse activateEmploye(String id, String performedBy, String ip) {
        Employe employe = findEmployeById(id);
        if (Boolean.TRUE.equals(employe.getIsActive())) {
            throw new BadRequestException("Ce compte employé est déjà actif");
        }
        employe.setIsActive(true);
        employe = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.ACTIVATE,
                "Employe", id, "Activation de : " + employe.getMatricule(), ip);
        return employeMapper.toResponse(employe);
    }

    /** US-6 : Responsable RH désactive un compte Employé */
    @Override
    public EmployeResponse desactivateEmploye(String id, String performedBy, String ip) {
        Employe employe = findEmployeById(id);
        if (Boolean.FALSE.equals(employe.getIsActive())) {
            throw new BadRequestException("Ce compte employé est déjà désactivé");
        }
        employe.setIsActive(false);
        employe = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.DEACTIVATE,
                "Employe", id, "Désactivation de : " + employe.getMatricule(), ip);
        return employeMapper.toResponse(employe);
    }

    /** US-7 : Responsable RH modifie un compte Employé */
    @Override
    public EmployeResponse updateEmploye(String id, UpdateEmployeRequest request,
                                          String performedBy, String ip) {
        Employe employe = findEmployeById(id);

        // Vérifie l'unicité email si changé
        if (request.getEmail() != null
                && !request.getEmail().equals(employe.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("L'email '" + request.getEmail() + "' est déjà utilisé");
        }

        employeMapper.updateFromRequest(request, employe);
        employe = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.UPDATE,
                "Employe", id, "Mise à jour de : " + employe.getMatricule(), ip);
        log.info("[RH] Employé mis à jour : {}", employe.getMatricule());

        return employeMapper.toResponse(employe);
    }

    /** Upload / remplacement de la photo d'un employé */
    @Override
    public EmployeResponse uploadPhoto(String id, MultipartFile photo,
                                        String performedBy, String ip) {
        Employe employe = findEmployeById(id);

        // Supprime l'ancienne photo si elle existe
        if (employe.getPhoto() != null) {
            fileStorageService.deletePhoto(employe.getPhoto());
        }

        String fileName = fileStorageService.storePhoto(photo, employe.getMatricule());
        employe.setPhoto(fileName);
        employe = employeRepository.save(employe);

        auditLogService.log(performedBy, AuditAction.UPLOAD_PHOTO,
                "Employe", id, "Photo mise à jour : " + fileName, ip);
        return employeMapper.toResponse(employe);
    }

    // ── Lecture / Recherche ──────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @Override
    public EmployeResponse getEmployeById(String id) {
        return employeMapper.toResponse(findEmployeById(id));
    }

    @Transactional(readOnly = true)
    @Override
    public EmployeResponse getEmployeByMatricule(String matricule) {
        Employe employe = employeRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employe", "matricule", matricule));
        return employeMapper.toResponse(employe);
    }

    /**
     * Recherche dynamique avec filtres multiples et pagination.
     
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeResponse> searchEmployes(EmployeSearchRequest req) {
        Sort sort = req.getSortDir().equalsIgnoreCase("desc")
                ? Sort.by(req.getSortBy()).descending()
                : Sort.by(req.getSortBy()).ascending();

        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), sort);
        Page<EmployeResponse> result = employeRepository
                .findAll(EmployeSpecification.build(req), pageable)
                .map(employeMapper::toResponse);
        return PagedResponse.of(result);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private ResponsableRH findResponsableRHById(String id) {
        return responsableRHRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ResponsableRH", "id", id));
    }

    private Employe findEmployeById(String id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employe", "id", id));
    }

    private void checkEmailUnique(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("L'email '" + email + "' est déjà utilisé");
        }
    }
}

