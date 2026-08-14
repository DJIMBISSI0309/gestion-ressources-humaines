 package com.hrm.ecorh.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hrm.ecorh.dto.request.DecisionDemandeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeRequest;
import com.hrm.ecorh.dto.request.DemandeCongeSearchRequest;
import com.hrm.ecorh.dto.request.JourFerieRequest;
import com.hrm.ecorh.dto.request.UpdateDemandeCongeRequest;
import com.hrm.ecorh.dto.response.CongeResponse;
import com.hrm.ecorh.dto.response.DemandeCongeResponse;
import com.hrm.ecorh.dto.response.JourFerieResponse;
import com.hrm.ecorh.entities.EtatConge;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

// /**
//  * CongeService — Logique métier des congés.
//  *
//  * POURQUOI extraire le matricule depuis le JWT ici ?
//  * Le claim "matricule" du JWT Keycloak identifie l'employé connecté sans
//  * qu'il puisse le falsifier (le token est signé par Keycloak). On l'utilise
//  * pour ne retourner que les congés de cet employé spécifique, garantissant
//  * qu'un employé ne peut pas lire les congés d'un collègue.
//  * C'est la défense fine par sujet (subject-based authorization) en complément
//  * des règles globales par rôle dans SecurityConfig.
//  */
// @Service
// @RequiredArgsConstructor
// @Transactional(readOnly = true)
 public interface CongeService {

  /**
   * Ajouter un jour ferie
   * @param req
   
   * @param performedBy
   * @param httpReq
   * @return
   * @throws ConflictException
   */
    
      @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
     JourFerieResponse  addJourFerie(JourFerieRequest req,
                                           String performedBy,
                                           HttpServletRequest httpReq);
   
     /**
   * Modifier un jour ferie
   * @param req
   * @param id
   * @param performedBy
   * @param httpReq
   * @return
   */  
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
  JourFerieResponse updateJourFerie(String id, JourFerieRequest req,
                                              String performedBy,
                                              HttpServletRequest httpReq) ;
     
    
      /**
   * Supprimer un jour ferie
   * @param id
   * @param performedBy
   * @param httpReq
   * @return
   */  
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")                                          
   void deleteJourFerie(String id, String performedBy,
                                 HttpServletRequest httpReq);

   
                                 
    /**
   * Valider ou Refuser une demande
   * @param req
   * @param demandeId
   * @param performedBy
   * @param httpReq
   * @return
   * @throws BadRequestException
   * @throws ResourceNotFoundException
   */   
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")  
  DemandeCongeResponse traiterDemande(String demandeId,
                                                DecisionDemandeRequest req,
                                                String performedBy,
                                                HttpServletRequest httpReq);
   
   /**
   * Ajouter une demande de conge
   * @param employeId
   * @param req
   * @param performedBy
   * @param httpReq
   * @return
   */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')") 
    DemandeCongeResponse createDemandeForEmploye(
            String employeId,
            DemandeCongeRequest req,
            String performedBy,
            HttpServletRequest httpReq);
   
    
    /**
   * Modifier une demande de conge
   * @param demandeId
   * @param req
   * @param performedBy
   * @param httpReq
   * @return
   * @throws BadRequestException
   */  
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')") 
  DemandeCongeResponse updateDemande(String demandeId,
                                               UpdateDemandeCongeRequest req,
                                               String performedBy,
                                               HttpServletRequest httpReq);  
    
                                               
   /**
   * Supprimer une demande de conge
   * @param demandeId
   * @param performedBy
   * @param httpReq
   * @return
   * @throws BadRequestException
   */ 
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")    
  void deleteDemande(String demandeId, String performedBy,
                               HttpServletRequest httpReq);
    
                               
    /**
   * Supprimer une demande de conge
   * @param req
   * @return
   */  
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')") 
    Page<DemandeCongeResponse> searchDemandes(DemandeCongeSearchRequest req);                        

     /**
   * Supprimer une demande de conge
   * @param page
   * @param size
   * @return
   */  
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')") 
    Page<DemandeCongeResponse> getDemandesEnAttente(int page, int size);

/**
   * consulter les jours feries
   * @param annee
   * @return
   */  
    @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')") 
    List<JourFerieResponse> getJoursFeries(String annee);

    /**
   * @param annee
   * @param page
   * @param size
   * @return
   */ 
  @PreAuthorize("hasAnyRole('EMPLOYE','RESPONSABLE_RH','ADMINISTRATEUR')") 
  Page<JourFerieResponse> getJoursFeriesPagine(String annee,
                                                          int page, int size);
  
    /**
   *  Consulter l'etat des demandes
   * @param employeId
   * @param etat
   * @param page
   * @param size
   * @return
   */ 
   @PreAuthorize("hasAnyRole('EMPLOYE')") 
   Page<DemandeCongeResponse> getMesDemandes(String employeId,
                                                      EtatConge etat,
                                                      int page, int size); 
    
                                                      

   /**
   * Soumettre une demande de conge
   * @param employeId
   * @param req
   * @param performedBy
   * @param httpReq
   * @return
   * @throws BadRequestException
   */ 
  @PreAuthorize("hasAnyRole('EMPLOYE')")
  DemandeCongeResponse soumettreDemandeEmploye(
            String employeId,
            DemandeCongeRequest req,
            String performedBy,
            HttpServletRequest httpReq);
   
  
  /**
   
   * @param id
   * @return
   */ 
  DemandeCongeResponse getDemandeById(String id);
  /**
   
   * @param employeId
   * @param page
   * @param size
   * @return
   */ 
  Page<CongeResponse> getCongesEmploye(String employeId,
                                                 int page, int size);
  
} 

