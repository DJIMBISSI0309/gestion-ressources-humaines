package com.hrm.ecorh.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
// import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrm.ecorh.config.SecurityConfig;
import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
// import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.security.JwtAuthenticationEntryPoint;

// import com.hrm.ecorh.security.JwtAuthenticationFilter;
import com.hrm.ecorh.security.JwtTokenProvider;
// import com.hrm.ecorh.security.impl.UserDetailsServiceImpl;
// import com.hrm.ecorh.security.JwtTokenProvider;
import com.hrm.ecorh.service.PersonnelService;


// import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * Tests d'intégration des contrôleurs avec MockMvc.
 * Spring Security est activé — on teste aussi les règles d'autorisation.
 */
/**
 * Tests d'intégration MockMvc — couche contrôleur seulement.
 *
 * <p>CORRECTION des erreurs de démarrage :
 * <ul>
 *   <li>{@code @MockBean JwtTokenProvider} — évite l'erreur
 *       "No qualifying bean of type JwtTokenProvider" dans {@code @WebMvcTest}.
 *       {@code JwtAuthenticationFilter} est un {@code @Component} chargé
 *       par Spring Security ; il a besoin de JwtTokenProvider qui n'est pas
 *       dans le contexte allégé de WebMvcTest.</li>
 *   <li>{@code @MockBean} supplémentaires pour UserDetailsService — même raison.</li>
 * </ul>
 */

@ActiveProfiles("test")
@WebMvcTest({AdminController.class, ResponsableRHController.class})
@Import({SecurityConfig.class, JwtAuthenticationEntryPoint.class})
@DisplayName("Controllers — Tests d'intégration MockMvc")
// @AutoConfigureMockMvc(addFilters = true)
class PersonnelControllerTest {

    @Autowired 
    private MockMvc     mockMvc;
    @Autowired 
    private ObjectMapper objectMapper;

    @MockBean 
    private PersonnelService personnelService;

  



    @MockBean
    private JwtTokenProvider jwtTokenProvider;



    @MockBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    // ══════════════════════════════════════════════════════════════════════════
    //  AdminController
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("POST /admin/responsables — Créer un ResponsableRH")
    class AdminCreateRHTests {

        private CreateResponsableRHRequest validRequest() {
            CreateResponsableRHRequest req = new CreateResponsableRHRequest();
            req.setNom("Dupont");
            req.setPrenom("Jean");
            req.setEmail("rh@test.com");
            req.setPassword("Password1");
            return req;
        }

        @Test
        @DisplayName(" 201 : Admin crée un ResponsableRH")
        @WithMockUser(roles = "ADMINISTRATEUR")
        void shouldReturn201_WhenAdminCreatesRH() throws Exception {
            ResponsableRHResponse resp =  ResponsableRHResponse.builder()
                    .id("rh-01").nom("Dupont").prenom("Marie")
                    .email("marie.dupont@test.com").isActive(true).build();

            when(personnelService.createResponsableRH(any(), any(), any()))
                    .thenReturn(resp);

            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.email").value("marie.dupont@test.com"));
                //     .andDo(print())
                //    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName(" 403 : Responsable RH ne peut pas créer un RH")
        @WithMockUser(roles = "RESPONSABLE_RH")
        void shouldReturn403_WhenRHTriesToCreateRH() throws Exception {
            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isForbidden());

            verify(personnelService, never()).createResponsableRH(any(), any(), any());
        }

        @Test
        @DisplayName(" 401 : Non authentifié")
        void shouldReturn401_WhenNotAuthenticated() throws Exception {
            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName(" 409 : Email déjà utilisé")
        @WithMockUser(roles = "ADMINISTRATEUR")
        void shouldReturn409_WhenEmailConflict() throws Exception {
            when(personnelService.createResponsableRH(any(), any(), any()))
                    .thenThrow(new ConflictException("Email déjà utilisé"));

            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isConflict());
                    
        }

        @Test
        @DisplayName(" 422 : Corps de requête invalide (email manquant)")
        @WithMockUser(roles = "ADMINISTRATEUR")
        void shouldReturn422_WhenRequestBodyInvalid() throws Exception {
            CreateResponsableRHRequest bad = new CreateResponsableRHRequest();
            bad.setNom("Dupont");
            bad.setPrenom("Marie");
            // email manquant intentionnellement

            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(bad)))
                    .andExpect(status().isBadRequest());
                    
        }
    
        @Test
        @DisplayName(" 401 : non authentifié")
        void shouldReturn401_WhenUnauthenticated() throws Exception {
            mockMvc.perform(post("/admin/responsables")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isUnauthorized());
        }
    

//     @Nested
//     @DisplayName("PATCH /admin/responsables/{id}/activate")
//     class AdminActivateRHTests {

//         @Test
//         @DisplayName(" 200 : Admin active un ResponsableRH")
//         @WithMockUser(roles = "ADMINISTRATEUR")
//         void shouldReturn200_WhenActivationSucceeds() throws Exception {
//             ResponsableRHResponse resp = new ResponsableRHResponse();
//             resp.setId("rh-01");
//             resp.setIsActive(true);

//             when(personnelService.activateResponsableRH(eq("rh-01"), any(), any()))
//                     .thenReturn(resp);

//             mockMvc.perform(patch("/admin/responsables/rh-01/activate")
//                             .with(csrf()))
//                     .andExpect(status().isOk())
//                     .andExpect(jsonPath("$.data.isActive").value(true));
//         }

//         @Test
//         @DisplayName(" 400 : Compte déjà actif")
//         @WithMockUser(roles = "ADMINISTRATEUR")
//         void shouldReturn400_WhenAlreadyActive() throws Exception {
//             when(personnelService.activateResponsableRH(any(), any(), any()))
//                     .thenThrow(new BadRequestException("Ce compte est déjà actif"));

//             mockMvc.perform(patch("/admin/responsables/rh-01/activate")
//                             .with(csrf()))
//                     .andExpect(status().isBadRequest());
//         }

//         @Test
//         @DisplayName(" 404 : ResponsableRH introuvable")
//         @WithMockUser(roles = "ADMINISTRATEUR")
//         void shouldReturn404_WhenRHNotFound() throws Exception {
//             when(personnelService.activateResponsableRH(any(), any(), any()))
//                     .thenThrow(new ResourceNotFoundException("ResponsableRH", "id", "bad-id"));

//             mockMvc.perform(patch("/admin/responsables/bad-id/activate")
//                             .with(csrf()))
//                     .andExpect(status().isNotFound());
//         }
 }

 // ══════════════════════════════════════════════════════════════════════════
    //  ResponsableRHController
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("GET /rh/employes — Liste des employés")
    class GetEmployeTests {

        @Test
        @DisplayName(" 200 : liste retournée pour RESPONSABLE_RH")
        @WithMockUser(roles = "RESPONSABLE_RH")
        void shouldReturn200_ForRH() throws Exception {
            mockMvc.perform(get("/rh/employes")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName(" 403 : EMPLOYE n'a pas accès à la liste RH")
        @WithMockUser(roles = "EMPLOYE")
        void shouldReturn403_ForEmploye() throws Exception {
            mockMvc.perform(get("/rh/employes"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName(" 401 : non authentifié")
        void shouldReturn401_WhenUnauthenticated() throws Exception {
            mockMvc.perform(get("/rh/employes"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /rh/employes — Créer un employé")
    class CreateEmployeTests {

        private CreateEmployeRequest validRequest() {
            CreateEmployeRequest req = new CreateEmployeRequest();
            req.setMatricule("EMP099");
            req.setNom("Martin");
            req.setPrenom("Paul");
            req.setEmail("paul.martin@test.com");
            req.setPassword("Employe@2026");
            req.setPost("Développeur");
            return req;
        }

        @Test
        @DisplayName(" 201 : employé créé par RESPONSABLE_RH")
        @WithMockUser(roles = {"RESPONSABLE_RH","ADMINISTRATEUR"})
        void shouldReturn201_WhenCreated() throws Exception {
            EmployeResponse resp = EmployeResponse.builder()
                    .id("emp-01").matricule("EMP099")
                    .nom("Martin").prenom("Paul")
                    .email("paul.martin@test.com").isActive(true).build();

            when(personnelService.createEmploye(any(), any(), any()))
                    .thenReturn(resp);

            mockMvc.perform(post("/rh/employes")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.matricule").value("EMP099"));
        }

        @Test
        @DisplayName(" 409 : matricule déjà utilisé")
        @WithMockUser(roles = {"RESPONSABLE_RH","ADMINISTRATEUR"})
        void shouldReturn409_WhenMatriculeExists() throws Exception {
            when(personnelService.createEmploye(any(), any(), any()))
                    .thenThrow(new ConflictException("Matricule déjà utilisé"));

            mockMvc.perform(post("/rh/employes")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest())))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName(" 422 : mot de passe trop court")
        @WithMockUser(roles = "RESPONSABLE_RH")
        void shouldReturn422_WhenPasswordTooShort() throws Exception {
            CreateEmployeRequest bad = validRequest();
            bad.setPassword("123");

            mockMvc.perform(post("/rh/employes")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(bad)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PATCH /rh/employes/{id}/desactivate — Désactiver")
    class DeactivateEmployeTests {

        @Test
        @DisplayName(" 200 : désactivé avec succès")
        @WithMockUser(roles ={"RESPONSABLE_RH","ADMINISTRATEUR"})
        void shouldReturn200_WhenDeactivated() throws Exception {
            EmployeResponse resp = EmployeResponse.builder()
                    .id("emp-01").isActive(false).build();
            when(personnelService.desactivateEmploye(eq("emp-01"), any(), any()))
                    .thenReturn(resp);

            mockMvc.perform(patch("/rh/employes/emp-01/desactivate").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.isActive").value(false));
        }

        @Test
        @DisplayName(" 404 : employé introuvable")
        @WithMockUser(roles = {"RESPONSABLE_RH","ADMINISTRATEUR"})
        void shouldReturn404_WhenNotFound() throws Exception {
            when(personnelService.desactivateEmploye(any(), any(), any()))
                    .thenThrow(new ResourceNotFoundException("Employe", "id", "bad"));

            mockMvc.perform(patch("/rh/employes/bad/desactivate").with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

}