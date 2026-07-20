package com.hrm.ecorh.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.request.UpdateEmployeRequest;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
import com.hrm.ecorh.entities.AuditAction;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.ResponsableRH;
import com.hrm.ecorh.entities.Role;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.EmployeMapper;
import com.hrm.ecorh.mapper.ResponsableRHMapper;
import com.hrm.ecorh.repository.AuditLogRepository;
import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.repository.ResponsableRHRepository;
import com.hrm.ecorh.repository.UserRepository;
import com.hrm.ecorh.service.impl.PersonnelServiceImpl;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du {@link PersonnelService}.
 *
 * Chaque user story est testée avec au moins :
 *  — le cas nominal (happy path)
 *  — les cas d'erreur (conflit, ressource manquante, état déjà correct)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PersonnelService — Tests unitaires")
class PersonnelServiceTest {

    // ── Mocks ─────────────────────────────────────────────────────────────────
    @Mock private ResponsableRHRepository  responsableRHRepository;
    @Mock private EmployeRepository        employeRepository;
    @Mock private UserRepository           userRepository;
    @Mock private AuditLogRepository       auditLogRepository;
    @Mock private PasswordEncoder          passwordEncoder;
    @Mock private EmployeMapper            employeMapper;
    @Mock private ResponsableRHMapper      responsableRHMapper;
    @Mock private FileStorageService       fileStorageService;
    @Mock private AuditLogService          auditLogService;

    @InjectMocks
    private PersonnelServiceImpl personnelService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private static final String PERFORMER = "admin@test.com";
    private static final String IP        = "127.0.0.1";

    private ResponsableRH buildRH(String id, boolean active) {
        ResponsableRH rh = new ResponsableRH();
        rh.setId(id);
        rh.setNom("Dupont");
        rh.setPrenom("Jean");
        rh.setEmail("rh@test.com");
        rh.setPassword("hashed");
        rh.setRole(Role.RESPONSABLE_RH);
        rh.setIsActive(active);
        rh.setConnecte(false);
        return rh;
    }

    private Employe buildEmploye(String id, boolean active) {
        Employe e = new Employe();
        e.setId(id);
        e.setMatricule("EMP001");
        e.setNom("Martin");
        e.setPrenom("Alice");
        e.setEmail("alice@test.com");
        e.setPassword("hashed");
        e.setRole(Role.EMPLOYE);
        e.setIsActive(active);
        e.setConnecte(false);
        e.setPost("Développeur");
        e.setCin("AB123456");
        e.setDateNaissance(LocalDate.of(1995, 6, 15));
        return e;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  US-1 à 3 : ADMINISTRATEUR → ResponsableRH
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("US-1 : Administrateur crée un compte Responsable RH")
    class CreateResponsableRHTests {

        private CreateResponsableRHRequest validRequest() {
            CreateResponsableRHRequest req = new CreateResponsableRHRequest();
            req.setNom("Dupont");
            req.setPrenom("Jean");
            req.setEmail("rh@test.com");
            req.setPassword("Password1");
            return req;
        }

        @Test
        @DisplayName(" Nominal : crée le ResponsableRH et retourne la réponse")
        void shouldCreateResponsableRH_WhenEmailIsUnique() {
            CreateResponsableRHRequest req = validRequest();
            ResponsableRH rh    = buildRH("rh-01", true);
            ResponsableRHResponse resp = new ResponsableRHResponse();
            resp.setId("rh-01");

            when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
            when(responsableRHMapper.toEntity(req)).thenReturn(rh);
            when(passwordEncoder.encode(req.getPassword())).thenReturn("hashed");
            when(responsableRHRepository.save(any())).thenReturn(rh);
            when(responsableRHMapper.toResponse(rh)).thenReturn(resp);

            ResponsableRHResponse result =
                    personnelService.createResponsableRH(req, PERFORMER, IP);

            assertThat(result.getId()).isEqualTo("rh-01");
            verify(responsableRHRepository).save(any(ResponsableRH.class));
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.CREATE),
                    eq("ResponsableRH"), anyString(), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Conflit : email déjà utilisé → ConflictException")
        void shouldThrowConflict_WhenEmailAlreadyExists() {
            CreateResponsableRHRequest req = validRequest();
            when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

            assertThatThrownBy(() ->
                    personnelService.createResponsableRH(req, PERFORMER, IP))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("rh@test.com");

            verify(responsableRHRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("US-2 : Administrateur active un compte Responsable RH")
    class ActivateResponsableRHTests {

        @Test
        @DisplayName(" Nominal : active un compte inactif")
        void shouldActivateInactiveRH() {
            ResponsableRH rh   = buildRH("rh-01", false);
            ResponsableRHResponse resp = new ResponsableRHResponse();

            when(responsableRHRepository.findById("rh-01")).thenReturn(Optional.of(rh));
            when(responsableRHRepository.save(rh)).thenReturn(rh);
            when(responsableRHMapper.toResponse(rh)).thenReturn(resp);

            personnelService.activateResponsableRH("rh-01", PERFORMER, IP);

            assertThat(rh.getIsActive()).isTrue();
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.ACTIVATE),
                    eq("ResponsableRH"), eq("rh-01"), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Déjà actif → BadRequestException")
        void shouldThrowBadRequest_WhenAlreadyActive() {
            ResponsableRH rh = buildRH("rh-01", true);
            when(responsableRHRepository.findById("rh-01")).thenReturn(Optional.of(rh));

            assertThatThrownBy(() ->
                    personnelService.activateResponsableRH("rh-01", PERFORMER, IP))
                    .isInstanceOf(BadRequestException.class);

            verify(responsableRHRepository, never()).save(any());
        }

        @Test
        @DisplayName(" ID inexistant → ResourceNotFoundException")
        void shouldThrowNotFound_WhenRHDoesNotExist() {
            when(responsableRHRepository.findById("bad-id")).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    personnelService.activateResponsableRH("bad-id", PERFORMER, IP))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("US-3 : Administrateur désactive un compte Responsable RH")
    class DeactivateResponsableRHTests {

        @Test
        @DisplayName(" Nominal : désactive un compte actif")
        void shouldDeactivateActiveRH() {
            ResponsableRH rh = buildRH("rh-01", true);
            when(responsableRHRepository.findById("rh-01")).thenReturn(Optional.of(rh));
            when(responsableRHRepository.save(rh)).thenReturn(rh);
            when(responsableRHMapper.toResponse(rh)).thenReturn(new ResponsableRHResponse());

            personnelService.desactivateResponsableRH("rh-01", PERFORMER, IP);

            assertThat(rh.getIsActive()).isFalse();
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.DEACTIVATE),
                    eq("ResponsableRH"), eq("rh-01"), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Déjà désactivé → BadRequestException")
        void shouldThrowBadRequest_WhenAlreadyInactive() {
            ResponsableRH rh = buildRH("rh-01", false);
            when(responsableRHRepository.findById("rh-01")).thenReturn(Optional.of(rh));

            assertThatThrownBy(() ->
                    personnelService.desactivateResponsableRH("rh-01", PERFORMER, IP))
                    .isInstanceOf(BadRequestException.class);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  US-4 à 7 : RESPONSABLE RH → Employé
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("US-4 : Responsable RH crée un compte Employé")
    class CreateEmployeTests {

        private CreateEmployeRequest validRequest() {
            CreateEmployeRequest req = new CreateEmployeRequest();
            req.setNom("Martin");
            req.setPrenom("Alice");
            req.setEmail("alice@test.com");
            req.setPassword("Password1");
            req.setMatricule("EMP001");
            req.setCin("AB123456");
            req.setPost("Développeur");
            req.setDateNaissance(LocalDate.of(1995, 6, 15));
            return req;
        }

        @Test
        @DisplayName(" Nominal : crée l'employé avec succès")
        void shouldCreateEmploye_WhenDataIsUnique() {
            CreateEmployeRequest req = validRequest();
            Employe employe = buildEmploye("emp-01", true);
            EmployeResponse resp = new EmployeResponse();
            resp.setId("emp-01");

            when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);
            when(employeRepository.existsByMatricule(req.getMatricule())).thenReturn(false);
            when(employeRepository.existsByCin(req.getCin())).thenReturn(false);
            when(employeMapper.toEntity(req)).thenReturn(employe);
            when(passwordEncoder.encode(anyString())).thenReturn("hashed");
            when(employeRepository.save(any())).thenReturn(employe);
            when(employeMapper.toResponse(employe)).thenReturn(resp);

            EmployeResponse result = personnelService.createEmploye(req, PERFORMER, IP);

            assertThat(result.getId()).isEqualTo("emp-01");
            verify(employeRepository).save(any(Employe.class));
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.CREATE),
                    eq("Employe"), anyString(), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Email déjà utilisé → ConflictException")
        void shouldThrowConflict_WhenEmailExists() {
            CreateEmployeRequest req = validRequest();
            when(userRepository.existsByEmail(req.getEmail())).thenReturn(true);

            assertThatThrownBy(() ->
                    personnelService.createEmploye(req, PERFORMER, IP))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("alice@test.com");

            verify(employeRepository, never()).save(any());
        }

        @Test
        @DisplayName(" Matricule déjà utilisé → ConflictException")
        void shouldThrowConflict_WhenMatriculeExists() {
            CreateEmployeRequest req = validRequest();
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(employeRepository.existsByMatricule("EMP001")).thenReturn(true);

            assertThatThrownBy(() ->
                    personnelService.createEmploye(req, PERFORMER, IP))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("EMP001");
        }

        @Test
        @DisplayName(" CIN déjà utilisé → ConflictException")
        void shouldThrowConflict_WhenCinExists() {
            CreateEmployeRequest req = validRequest();
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(employeRepository.existsByMatricule(any())).thenReturn(false);
            when(employeRepository.existsByCin("AB123456")).thenReturn(true);

            assertThatThrownBy(() ->
                    personnelService.createEmploye(req, PERFORMER, IP))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("AB123456");
        }
    }

    @Nested
    @DisplayName("US-5 : Responsable RH active un compte Employé")
    class ActivateEmployeTests {

        @Test
        @DisplayName(" Nominal : active un employé inactif")
        void shouldActivateInactiveEmploye() {
            Employe employe = buildEmploye("emp-01", false);
            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));
            when(employeRepository.save(employe)).thenReturn(employe);
            when(employeMapper.toResponse(employe)).thenReturn(new EmployeResponse());

            personnelService.activateEmploye("emp-01", PERFORMER, IP);

            assertThat(employe.getIsActive()).isTrue();
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.ACTIVATE),
                    eq("Employe"), eq("emp-01"), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Déjà actif → BadRequestException")
        void shouldThrow_WhenEmployeAlreadyActive() {
            Employe employe = buildEmploye("emp-01", true);
            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));

            assertThatThrownBy(() ->
                    personnelService.activateEmploye("emp-01", PERFORMER, IP))
                    .isInstanceOf(BadRequestException.class);

            verify(employeRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("US-6 : Responsable RH désactive un compte Employé")
    class DeactivateEmployeTests {

        @Test
        @DisplayName(" Nominal : désactive un employé actif")
        void shouldDeactivateActiveEmploye() {
            Employe employe = buildEmploye("emp-01", true);
            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));
            when(employeRepository.save(employe)).thenReturn(employe);
            when(employeMapper.toResponse(employe)).thenReturn(new EmployeResponse());

            personnelService.desactivateEmploye("emp-01", PERFORMER, IP);

            assertThat(employe.getIsActive()).isFalse();
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.DEACTIVATE),
                    eq("Employe"), eq("emp-01"), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Déjà désactivé → BadRequestException")
        void shouldThrow_WhenEmployeAlreadyInactive() {
            Employe employe = buildEmploye("emp-01", false);
            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));

            assertThatThrownBy(() ->
                    personnelService.desactivateEmploye("emp-01", PERFORMER, IP))
                    .isInstanceOf(BadRequestException.class);
        }
    }

    @Nested
    @DisplayName("US-7 : Responsable RH modifie un compte Employé")
    class UpdateEmployeTests {

        @Test
        @DisplayName(" Nominal : modifie les champs non nuls")
        void shouldUpdateEmploye_WhenDataIsValid() {
            Employe employe = buildEmploye("emp-01", true);
            UpdateEmployeRequest req = new UpdateEmployeRequest();
            req.setPost("Chef de projet");
            req.setTelephone("+33612345678");
            EmployeResponse resp = new EmployeResponse();
            resp.setId("emp-01");

            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));
            when(employeRepository.save(employe)).thenReturn(employe);
            when(employeMapper.toResponse(employe)).thenReturn(resp);

            EmployeResponse result = personnelService.updateEmploye(
                    "emp-01", req, PERFORMER, IP);

            assertThat(result.getId()).isEqualTo("emp-01");
            verify(employeMapper).updateFromRequest(req, employe);
            verify(auditLogService).log(eq(PERFORMER), eq(AuditAction.UPDATE),
                    eq("Employe"), eq("emp-01"), anyString(), eq(IP));
        }

        @Test
        @DisplayName(" Nouvel email déjà pris → ConflictException")
        void shouldThrowConflict_WhenNewEmailAlreadyTaken() {
            Employe employe = buildEmploye("emp-01", true);
            UpdateEmployeRequest req = new UpdateEmployeRequest();
            req.setEmail("taken@test.com");

            when(employeRepository.findById("emp-01")).thenReturn(Optional.of(employe));
            when(userRepository.existsByEmail("taken@test.com")).thenReturn(true);

            assertThatThrownBy(() ->
                    personnelService.updateEmploye("emp-01", req, PERFORMER, IP))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("taken@test.com");

            verify(employeRepository, never()).save(any());
        }

        @Test
        @DisplayName(" Employé inexistant → ResourceNotFoundException")
        void shouldThrowNotFound_WhenEmployeDoesNotExist() {
            when(employeRepository.findById("bad-id")).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    personnelService.updateEmploye("bad-id",
                            new UpdateEmployeRequest(), PERFORMER, IP))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}