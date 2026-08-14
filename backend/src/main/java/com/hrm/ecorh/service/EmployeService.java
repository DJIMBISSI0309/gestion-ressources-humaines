 package com.hrm.ecorh.service;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hrm.ecorh.dto.request.DecisionDemandeEmployeRequest;
import com.hrm.ecorh.dto.request.DemandeCompetenceRequest;
import com.hrm.ecorh.dto.request.DemandeFormationRequest;
import com.hrm.ecorh.dto.request.DemandeMobiliteRequest;
import com.hrm.ecorh.dto.request.UpdateProfilRequest;
import com.hrm.ecorh.dto.response.DemandeCompetenceResponse;
import com.hrm.ecorh.dto.response.DemandeFormationResponse;
import com.hrm.ecorh.dto.response.DemandeMobiliteResponse;
import com.hrm.ecorh.dto.response.ProfilResponse;
import com.hrm.ecorh.entities.StatutDemande;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

public interface EmployeService {

    /**
    * Modifier un profil
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    */
    @PreAuthorize("hasAnyRole('EMPLOYE')")
     ProfilResponse updateProfil(String employeId,
                                        UpdateProfilRequest req,
                                        String performedBy,
                                        HttpServletRequest httpReq);

    /**
    * Consulter le profil
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')")
    DemandeFormationResponse soumettreDemandeFormation(
            String employeId,
            DemandeFormationRequest req,
            String performedBy,
            HttpServletRequest httpReq);
            
   /**
    * Annuler la demande de formation
    *@param employeId
    *@param demandeId
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')")
     DemandeFormationResponse annulerDemandeFormation(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq);
    
   
    /**
    * Traiter une demande de formation
    
    *@param demandeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
    DemandeFormationResponse traiterDemandeFormation(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq); 
            
   /**
    * Lister les demandes de formations
    
    *@param employeId
    *@param statut
    *@param  page
    *@param size
    *@return
   
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')") 
    Page<DemandeFormationResponse> getMesDemandesFormation(
            String employeId, StatutDemande statut, int page, int size);
    
    /**
    *@param statut
    *@param  page
    *@param size
    *@return
   
    */ 
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
    Page<DemandeFormationResponse> getAllDemandesFormation(
            StatutDemande statut, int page, int size); 
            
    
     /**
    * Soumettre une demande de mobilite
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ConflictException
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')")
     DemandeMobiliteResponse soumettreDemandeMobilite(
            String employeId,
            DemandeMobiliteRequest req,
            String performedBy,
            HttpServletRequest httpReq);
    
            
    /**
    * Annulation demande de mobilite
    *@param employeId
    *@param demandeId
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')") 
    DemandeMobiliteResponse annulerDemandeMobilite(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq);       
    
    
      /**
    * Traiter une demande de mobilite
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
    DemandeMobiliteResponse traiterDemandeMobilite(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq);
    
    /**
    * 
    *@param employeId
    *@param statut
    *@param  page
    *@param size
    *@return
   
    */  
    @PreAuthorize("hasAnyRole('EMPLOYE')")
    Page<DemandeMobiliteResponse> getMesDemandeMobilite(
            String employeId, StatutDemande statut, int page, int size);

   
    /**
    * 
    *@param statut
    *@param  page
    *@param size
    *@return
    */ 
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
    Page<DemandeMobiliteResponse> getAllDemandeMobilite(
            StatutDemande statut, int page, int size);
    
   
      /**
    * Soumettre une demande de competence
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ConflictException
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')")
    DemandeCompetenceResponse soumettreDemandeCompetence(
            String employeId,
            DemandeCompetenceRequest req,
            String performedBy,
            HttpServletRequest httpReq); 
    
    
    /**
    * Annuler une demande de competence
    *@param employeId
    *@param demandeId
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('EMPLOYE')")
    DemandeCompetenceResponse annulerDemandeCompetence(
            String employeId, String demandeId,
            String performedBy, HttpServletRequest httpReq); 
            
    /**
    * traiter une demande de competence
    *@param demandeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws  ResourceNotFoundException
    */ 
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH')")
     DemandeCompetenceResponse traiterDemandeCompetence(
            String demandeId,
            DecisionDemandeEmployeRequest req,
            String performedBy,
            HttpServletRequest httpReq);
    
     /**
    * 
    *@param employeId
    *@param statut
    *@param  page
    *@param size
    *@return
   
    */  
    @PreAuthorize("hasAnyRole('EMPLOYE')") 
    Page<DemandeCompetenceResponse> getMesDemandesCompetence(
            String employeId, StatutDemande statut, int page, int size);
    
     /**
    * 
    *@param statut
    *@param  page
    *@param size
    *@return
    */  
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')") 
    Page<DemandeCompetenceResponse> getAllDemandesCompetence(
            StatutDemande statut, int page, int size);        
 }

