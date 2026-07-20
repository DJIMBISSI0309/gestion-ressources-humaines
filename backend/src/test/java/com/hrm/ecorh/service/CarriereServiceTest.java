package com.hrm.ecorh.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.*;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CheminProgressionRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.ObjectifRequest;
import com.hrm.ecorh.dto.request.PosteActuelRequest;
import com.hrm.ecorh.dto.request.UpdateCarriereRequest;
import com.hrm.ecorh.dto.response.BesoinFormationResponse;
import com.hrm.ecorh.dto.response.CarriereResponse;
import com.hrm.ecorh.dto.response.CompetenceResponse;
import com.hrm.ecorh.dto.response.MobiliteResponse;
import com.hrm.ecorh.dto.response.ObjectifResponse;
import com.hrm.ecorh.entities.BesoinFormation;
import com.hrm.ecorh.entities.Carriere;
import com.hrm.ecorh.entities.CheminProgression;
import com.hrm.ecorh.entities.Competence;
import com.hrm.ecorh.entities.Employe;
import com.hrm.ecorh.entities.Mobilite;
import com.hrm.ecorh.entities.Objectif;
import com.hrm.ecorh.entities.PlanCarriere;
import com.hrm.ecorh.entities.PosteActuel;
import com.hrm.ecorh.entities.Role;
import com.hrm.ecorh.entities.StatutBesoin;
import com.hrm.ecorh.entities.StatutObjectif;
import com.hrm.ecorh.exception.BadRequestException;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.mapper.CarriereMapper;

import com.hrm.ecorh.repository.BesoinFormationRepository;
import com.hrm.ecorh.repository.CarriereRepository;
import com.hrm.ecorh.repository.CompetenceRepository;
import com.hrm.ecorh.repository.EmployeRepository;
import com.hrm.ecorh.repository.MobiliteRepository;
import com.hrm.ecorh.repository.ObjectifRepository;
import com.hrm.ecorh.service.impl.CarriereServiceImpl;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CarriereService -Tests unitaires")
public class CarriereServiceTest {

    @Mock
    private CarriereRepository carriereRepository;
    @Mock
    private CompetenceRepository competenceRepository;
    @Mock
    private BesoinFormationRepository besoinRepository;
    @Mock
    private MobiliteRepository mobiliteRepository;
    @Mock
    private ObjectifRepository objectifRepository;
    @Mock 
    private EmployeRepository employeRepository;
    @Mock
    private CarriereMapper carriereMapper;
    @Mock
    private AuditLogService auditLogService;
    
    @InjectMocks
    private CarriereServiceImpl carriereService;

    private static final String PERFORMER = "rh@test.com";
    // private static final String IP ="127.0.0.1";
    private static final String EMPLOYE_ID="emp-01";
    private static final String CARRIERE_ID="car-01";
    

    private Employe buildEmploye(){
        Employe e=new Employe();
        e.setId(EMPLOYE_ID);
        e.setMatricule("EMP001");
        e.setNom("Martin");
        e.setPrenom("alice");
        e.setEmail("alicetest@.com");
        e.setRole(Role.EMPLOYE);
        e.setIsActive(true);
        return e;
    }
    private Carriere buildCarriere(Employe emp){
        Carriere c=new Carriere();
        c.setId(CARRIERE_ID);
        c.setEmploye(emp);
        c.setCompetences(new ArrayList<>());
        c.setBesoinsFormation(new ArrayList<>());
        c.setMobilites(new ArrayList<>());
        return c;
    }
    private PlanCarriere builPlan(String planId){
        PlanCarriere p=new PlanCarriere();
        p.setId(planId);
        p.setObjectifs(new ArrayList<>());
        return p;
    }
    @Nested
    @DisplayName("Ajouter une competence")
    class AddCompetenceTests{
        
        @Test
        @DisplayName("Nominal: competence ajoute")
        void shouldAddCompetence_WhenNotDuplicate(){
            Employe emp=buildEmploye();
            Carriere carriere=buildCarriere(emp);
            CompetenceRequest req=new CompetenceRequest();
            req.setNom("java");
            req.setNiveau("Expert");
            req.setDateAcquisition(LocalDate.of(2022,1,1));

            Competence entity=new Competence();
            entity.setId("cmp-01");
            entity.setNom("Java");

            CompetenceResponse resp=CompetenceResponse.builder()
                .id("cmp-01").nom("java").build();
            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
              .thenReturn(Optional.of(carriere));
            when(competenceRepository.existsByCarriereIdAndNomIgnoreCase(
                CARRIERE_ID,"java"
            )).thenReturn(false);
            when(carriereMapper.toCompetenceEntity(req)).thenReturn(entity); 
            when(competenceRepository.save(any())).thenReturn(entity);
            when(carriereMapper.toCompetenceResponse(entity)).thenReturn(resp);
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
           // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            CompetenceResponse result=carriereService.addCompetence(EMPLOYE_ID,req,PERFORMER,request);

            assertThat(result.getId()).isEqualTo("cmp-01");
            verify(competenceRepository).save(entity);
            verify(auditLogService).log(eq(PERFORMER),any(),eq("Competence"),anyString(),anyString(),eq(request));

        }
     @Test
     @DisplayName("Doublon: Competence deja present") 
     void shouldThrowConflict_When_CompetenceAlreadyExists(){
        Carriere carriere =buildCarriere(buildEmploye());
        CompetenceRequest req=new CompetenceRequest();
        req.setNom("java");
        when(carriereRepository.findByEmployeId(EMPLOYE_ID))
          .thenReturn(Optional.of(carriere));
         HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
       // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
          when(competenceRepository.existsByCarriereIdAndNomIgnoreCase(CARRIERE_ID, "java")).thenReturn(true);
          assertThatThrownBy(()->
             carriereService.addCompetence(EMPLOYE_ID, req, PERFORMER, request))
               .isInstanceOf(ConflictException.class)
               .hasMessageContaining("java");
          verify(competenceRepository,never()).save(any());     
     }
     @Test
     @DisplayName("Auto-init: carriere cree automatiquement")
     void shouldAutoInitCarriere_whenNotExists(){
        Employe emp=buildEmploye();
        CompetenceRequest req=new CompetenceRequest();
        req.setNom("Python");

        Carriere newCarriere=buildCarriere(emp);
        Competence entity=new Competence();
        entity.setId("cmp-02");
        entity.setNom("Python");

        when(carriereRepository.findByEmployeId(EMPLOYE_ID)).thenReturn(Optional.empty());
        when(employeRepository.findById(EMPLOYE_ID))
           .thenReturn(Optional.of(emp));
        when(carriereRepository.save(any())).thenReturn(newCarriere);
        when(competenceRepository.existsByCarriereIdAndNomIgnoreCase(any(), any()))  
            .thenReturn(false);
        when(carriereMapper.toCompetenceEntity(req)).thenReturn(entity);
        when(competenceRepository.save(any())).thenReturn(entity);
        when(carriereMapper.toCompetenceResponse(entity))
           .thenReturn(CompetenceResponse.builder().id("cmp-02").build());
        
           HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
       // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        CompetenceResponse result=carriereService.addCompetence(EMPLOYE_ID, req, PERFORMER, request);
           assertThat(result.getId()).isEqualTo("cmp-02");
        verify(carriereRepository,atLeastOnce()).save(any());   
     
    }
    @Test
    @DisplayName("Employe inexistant lors de l'auto-init")
    void shouldThrowNotFound_whenEmployeDoesNotExit(){
        HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
       // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when( carriereRepository.findByEmployeId(EMPLOYE_ID)).thenReturn(Optional.empty());
     when(employeRepository.findById(EMPLOYE_ID)).thenReturn(Optional.empty()); 
    assertThatThrownBy(() ->
        carriereService.addCompetence(EMPLOYE_ID,new CompetenceRequest(), PERFORMER, request)).isInstanceOf(ResourceNotFoundException.class);    
    }

    }
   @Nested 
   @DisplayName("Ajouter un besoin de formation")
   class AddBesoinTests{
        @Test
        @DisplayName("Nominal: besoin de formation ajoute avec succes")
        void shouldAddBesoin(){
            
            Carriere carriere=buildCarriere(buildEmploye());
            BesoinFormationRequest req=new BesoinFormationRequest();
            req.setType("Technique");
            req.setDescription("Formation spring boot avance");
            req.setPriorite("Haute");
            req.setEcheance(LocalDate.now().plusMonths(3));

            BesoinFormation entity=new BesoinFormation();
            entity.setId("bf-01");
            entity.setType("Technique");
            entity.setStatut(StatutBesoin.EN_ATTENTE);

            BesoinFormationResponse resp=BesoinFormationResponse.builder()
                   .id("bf-01")
                   .type("Technique")
                   .statut(StatutBesoin.EN_ATTENTE)
                   .build();
             when(carriereRepository.findByEmployeId(EMPLOYE_ID))
               .thenReturn(Optional.of(carriere));
              
            when(carriereMapper.toBesoinEntity(req)).thenReturn(entity);
            when(besoinRepository.save(any())).thenReturn(entity);
            when(carriereMapper.toBesoinResponse(entity)).thenReturn(resp);
              HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            BesoinFormationResponse result=carriereService.addBesoinFormation(EMPLOYE_ID,req,PERFORMER,request);
            assertThat(result.getId()).isEqualTo("bf-01");
            assertThat(result.getStatut()).isEqualTo(StatutBesoin.EN_ATTENTE);
            verify(besoinRepository).save(entity);


        }

         @Test
        @DisplayName(" Lecture filtrée par statut")
        void shouldReturnFilteredBesoins() {
            Carriere carriere = buildCarriere(buildEmploye());
            Pageable pageable = PageRequest.of(0, 10, Sort.by("echeance").ascending());

            Page<BesoinFormation> page = new PageImpl<>(List.of());

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            when(besoinRepository.findByCarriereIdAndStatut(
                    CARRIERE_ID, StatutBesoin.EN_ATTENTE, pageable))
                    .thenReturn(page);

            Page<BesoinFormationResponse> result =
                    carriereService.getBesoinsFormation(
                            EMPLOYE_ID, StatutBesoin.EN_ATTENTE, 0, 10);

            assertThat(result).isEmpty();
        }
   }

   // ══════════════════════════════════════════════════════════════════════════
    //  US-3 : Mobilités internes
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("US-3 : Ajouter une mobilité interne")
    class AddMobiliteTests {

        @Test
        @DisplayName(" Nominal : mobilité enregistrée et poste actuel mis à jour")
        void shouldAddMobilite_AndUpdatePosteActuel() {
            Carriere carriere = buildCarriere(buildEmploye());
            MobiliteRequest req = new MobiliteRequest();
            req.setType("Promotion");
            req.setAncienPoste("Développeur Junior");
            req.setNouveauPoste("Développeur Senior");
            req.setDate(LocalDate.now());
            req.setRaison("Excellentes performances");

            Mobilite entity = new Mobilite();
            entity.setId("mob-01");
            entity.setType("Promotion");
            entity.setNouveauPoste("Développeur Senior");
            entity.setDate(LocalDate.now());

            MobiliteResponse resp = MobiliteResponse.builder()
                    .id("mob-01").type("Promotion").build();

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            when(carriereMapper.toMobiliteEntity(req)).thenReturn(entity);
            when(mobiliteRepository.save(any())).thenReturn(entity);
            when(carriereMapper.toMobiliteResponse(entity)).thenReturn(resp);
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            MobiliteResponse result =
                    carriereService.addMobilite(EMPLOYE_ID, req, PERFORMER, request);

            assertThat(result.getId()).isEqualTo("mob-01");
            // Vérification que le poste actuel a été mis à jour
            assertThat(carriere.getPosteActuel()).isNotNull();
            assertThat(carriere.getPosteActuel().getTitre())
                    .isEqualTo("Développeur Senior");

            verify(mobiliteRepository).save(entity);
            verify(auditLogService).log(eq(PERFORMER), any(), eq("Mobilite"),
                    anyString(), anyString(), eq(request));
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  US-4 : Objectifs
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("US-4 : Ajouter un objectif")
    class AddObjectifTests {

        @Test
        @DisplayName(" Nominal : objectif ajouté avec plan auto-créé")
        void shouldAddObjectif_WithAutoPlanCreation() {
            Carriere carriere = buildCarriere(buildEmploye());
            // Pas de plan encore
            ObjectifRequest req = new ObjectifRequest();
            req.setDescription("Obtenir la certification AWS");
            req.setEcheance(LocalDate.now().plusMonths(6));

            Objectif entity = new Objectif();
            entity.setId("obj-01");
            entity.setDescription("Obtenir la certification AWS");
            entity.setStatut(StatutObjectif.EN_COURS);

            ObjectifResponse resp = ObjectifResponse.builder()
                    .id("obj-01")
                    .description("Obtenir la certification AWS")
                    .statut(StatutObjectif.EN_COURS)
                    .build();

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            // when(carriereRepository.save(any(Carriere.class))).thenReturn(carriere);
            when(carriereMapper.toObjectifEntity(req)).thenReturn(entity);
            when(objectifRepository.save(any())).thenReturn(entity);
            when(carriereMapper.toObjectifResponse(entity)).thenReturn(resp);
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            ObjectifResponse result =
                    carriereService.addObjectif(EMPLOYE_ID, req, PERFORMER, request);

            assertThat(result.getId()).isEqualTo("obj-01");
            assertThat(result.getStatut()).isEqualTo(StatutObjectif.EN_COURS);
            // Un PlanCarriere a été créé automatiquement
            assertThat(carriere.getPlanCarriere()).isNotNull();
        }

        @Test
        @DisplayName(" Mise à jour statut d'un objectif")
        void shouldUpdateObjectifStatut() {
            Carriere carriere = buildCarriere(buildEmploye());
            PlanCarriere plan = builPlan("plan-01");
            carriere.setPlanCarriere(plan);

            ObjectifRequest req = new ObjectifRequest();
            req.setStatut(StatutObjectif.ATTEINT);

            Objectif existing = new Objectif();
            existing.setId("obj-01");
            existing.setStatut(StatutObjectif.EN_COURS);
            existing.setPlanCarriere(plan);

            ObjectifResponse resp = ObjectifResponse.builder()
                    .id("obj-01").statut(StatutObjectif.ATTEINT).build();

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            when(objectifRepository.findByIdAndPlanCarriereId("obj-01", "plan-01"))
                    .thenReturn(Optional.of(existing));
            when(objectifRepository.save(existing)).thenReturn(existing);
            when(carriereMapper.toObjectifResponse(existing)).thenReturn(resp);
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            // Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            ObjectifResponse result = carriereService.updateObjectif(
                    EMPLOYE_ID, "obj-01", req, PERFORMER, request);

            assertThat(result.getStatut()).isEqualTo(StatutObjectif.ATTEINT);
        }

        @Test
        @DisplayName(" Plan inexistant lors de la lecture des objectifs → BadRequestException")
        void shouldThrowBadRequest_WhenNoPlanExists() {
            Carriere carriere = buildCarriere(buildEmploye());
            // Aucun plan

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));

            assertThatThrownBy(() ->
                    carriereService.getObjectifs(EMPLOYE_ID, null, 0, 10))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("plan de carrière");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  US-5 : Modifier la carrière
    // ══════════════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("US-5 : Modifier une carrière")
    class UpdateCarriereTests {

        @Test
        @DisplayName(" Mise à jour du poste actuel")
        void shouldUpdatePosteActuel() {
            Carriere carriere = buildCarriere(buildEmploye());
            PosteActuelRequest posteReq = new PosteActuelRequest();
            posteReq.setTitre("Tech Lead");
            posteReq.setDepartement("R&D");
            posteReq.setNiveau("Senior");

            UpdateCarriereRequest req = new UpdateCarriereRequest();
            req.setPosteActuel(posteReq);

            PosteActuel newPoste = new PosteActuel();
            newPoste.setTitre("Tech Lead");

            CarriereResponse resp = CarriereResponse.builder()
                    .id(CARRIERE_ID).build();

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            when(carriereMapper.toPosteEntity(posteReq)).thenReturn(newPoste);
            when(carriereRepository.save(carriere)).thenReturn(carriere);
            when(carriereMapper.toCarriereResponse(carriere)).thenReturn(resp);
             HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            //Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            CarriereResponse result =
                    carriereService.updateCarriere(EMPLOYE_ID, req, PERFORMER, request);

            assertThat(result.getId()).isEqualTo(CARRIERE_ID);
            assertThat(carriere.getPosteActuel().getTitre()).isEqualTo("Tech Lead");
            verify(auditLogService).log(eq(PERFORMER), any(), eq("Carriere"),
                    anyString(), anyString(), eq(request));
        }

        @Test
        @DisplayName(" Mise à jour du chemin de progression avec création auto du plan")
        void shouldUpdateCheminProgression_WithAutoPlan() {
            Carriere carriere = buildCarriere(buildEmploye());

            CheminProgressionRequest cheminReq = new CheminProgressionRequest();
            cheminReq.setPosteSouhaite("Architecte Cloud");
            cheminReq.setDelaiEstime(24);
            cheminReq.setCompetencesRequises(List.of("AWS", "Kubernetes"));

            UpdateCarriereRequest req = new UpdateCarriereRequest();
            req.setCheminProgression(cheminReq);

            CheminProgression chemin = new CheminProgression();
            chemin.setPosteSouhaite("Architecte Cloud");

            CarriereResponse resp = CarriereResponse.builder().id(CARRIERE_ID).build();

            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.of(carriere));
            when(carriereRepository.save(any())).thenReturn(carriere);
            when(carriereMapper.toCheminEntity(cheminReq)).thenReturn(chemin);
            when(carriereMapper.toCarriereResponse(carriere)).thenReturn(resp);
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            //Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            carriereService.updateCarriere(EMPLOYE_ID, req, PERFORMER, request);

            // Le plan a été créé avec le chemin
            assertThat(carriere.getPlanCarriere()).isNotNull();
            assertThat(carriere.getPlanCarriere().getCheminProgression())
                    .isNotNull();
        }

        @Test
        @DisplayName(" Carrière inexistante → ResourceNotFoundException")
        void shouldThrowNotFound_WhenCarriereDoesNotExist() {
            when(carriereRepository.findByEmployeId(EMPLOYE_ID))
                    .thenReturn(Optional.empty());
            HttpServletRequest request= Mockito.mock(HttpServletRequest.class);
            //Mockito.when(request.getRemoteAddr()).thenReturn("127.0.0.1");
            assertThatThrownBy(() ->
                    carriereService.updateCarriere(
                            EMPLOYE_ID, new UpdateCarriereRequest(), PERFORMER, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
    

}
