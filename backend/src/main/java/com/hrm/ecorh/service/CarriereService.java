 package com.hrm.ecorh.service;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;

import com.hrm.ecorh.dto.request.BesoinFormationRequest;
import com.hrm.ecorh.dto.request.CompetenceRequest;
import com.hrm.ecorh.dto.request.MobiliteRequest;
import com.hrm.ecorh.dto.request.ObjectifRequest;
import com.hrm.ecorh.dto.request.UpdateCarriereRequest;
import com.hrm.ecorh.dto.response.BesoinFormationResponse;
import com.hrm.ecorh.dto.response.CarriereResponse;
import com.hrm.ecorh.dto.response.CompetenceResponse;
import com.hrm.ecorh.dto.response.MobiliteResponse;
import com.hrm.ecorh.dto.response.ObjectifResponse;
import com.hrm.ecorh.entities.StatutBesoin;
import com.hrm.ecorh.entities.StatutObjectif;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

public interface CarriereService{

     @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINSTRATEUR')")

    /** 
     * initialise une carriere vide pour un employe
     * @param employeId
     * @param performedBy
     * @param httpReq 
     * @return 
     * @throws ConflictException 
     */
    CarriereResponse initCarriere(String employeId,
                                          String performedBy,
                                          HttpServletRequest httpReq);

   /**
    * Ajouter une competence
    *@param employeId
    *@param req
    *@param  performedBy
    *@param httpReq
    *@return
    *@throws ConflictException
    */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    CompetenceResponse addCompetence(String employeId,
                                             CompetenceRequest req,
                                             String performedBy,
                                             HttpServletRequest httpReq);

 /**
  * mettre a jour une competence
  *@param employeId
  *@param competenceId
  *@param performedBy
  *@param httpReq
  *@param req
  *@return
  *@throws ConflictException
  */
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
   CompetenceResponse updateCompetence(String employeId,
                                                String competenceId,
                                                 CompetenceRequest req,
                                                 String performedBy,
                                                 HttpServletRequest httpReq);
  /**
   * Suppression d'une competence
   * @param employeId
   * @param competenceId
   * @param performedBy
   * @param httpReq
   * @return
   */
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
  void deleteCompetence(String employeId, String competenceId,
                                  String performedBy, HttpServletRequest httpReq);

    /**
     * Liste paginee des competences d'un employe
     * @param employeId
     * @param page
     * @param size
     * @return
     */
    
    Page<CompetenceResponse> getCompetences(String employeId,
                                                    int page, int size);
    
    /**
     * Ajouter un besion de formation
     * @param employeId
     * @param req
     * @param performedBy
     * @param httpReq
     * @return
     
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    BesoinFormationResponse addBesoinFormation(String employeId,
                                                       BesoinFormationRequest req,
                                                        String performedBy,
                                                        HttpServletRequest httpReq);
    
    /**
     * Mettre a jour un besion de formation
     * @param employeId
     * @param besoinId
     * @param performedBy
     * @param httpReq
     * @return
     * @throws ResourceNotFoundException
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    BesoinFormationResponse updateBesoinFormation(String employeId,
                                                          String besoinId,
                                                           BesoinFormationRequest req,
                                                           String performedBy,
                                                           HttpServletRequest httpReq);
    /**
     * Liste paginée avec filtre 
     * @param employeId
     * @param page
     * @param size
     * @param statut
     * @return
     */
    Page<BesoinFormationResponse> getBesoinsFormation(String employeId,
                                                              StatutBesoin statut,
                                                              int page, int size);
  /**
   * Ajouter une mobilite
   * @param employeId
   * @param req
   * @param performedBy
   * @param httpReq
   * @return
   */
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
  MobiliteResponse addMobilite(String employeId,
                                          MobiliteRequest req,
                                          String performedBy,
                                          HttpServletRequest httpReq);
 
/**
 * Historiques des mobilites (ordre chronologique inverse)
 * @param employeId
 * @param page
 * @param size
 * @return
 */
 @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
Page<MobiliteResponse> getMobilites(String employeId, int page, int size);

/**
 * Ajouter un objectif
 * @param employeId
 * @param req
 * @param performedBy
 * @param httpReq
 *@return
 */
ObjectifResponse addObjectif(String employeId,
                                          ObjectifRequest req,
                                          String performedBy,
                                         HttpServletRequest httpReq);
  
/**
 * mise a jour statut ou description objectif
 * @param employeId
 * @param req
 * @param performedBy
 * @param objectifId
 * @param httpReq
 * @return  
 * */ 
 @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
ObjectifResponse updateObjectif(String employeId,
                                             String objectifId,
                                             ObjectifRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq);                                      
    
/**
 * objectif du plan de carriere filtrable par statut
 * @param employeId
 * @param page
 * @param size
 * @param statut
 * @return
 */
Page<ObjectifResponse> getObjectifs(String employeId,
                                                 StatutObjectif statut,
                                                 int page, int size);
/**
 * Modifier une carriere (poste actuel + chemin de progression)
 * @param employeId
 * @param req
 * @param performedBy
 * @param httpReq
 * @return
 */
 CarriereResponse updateCarriere(String employeId,
                                            UpdateCarriereRequest req,
                                             String performedBy,
                                             HttpServletRequest httpReq);
/**
 * Lecture Vue complete de la carriere
 * @param employeId
 * @return
 * @throws ResourceNotFoundException 
 */
CarriereResponse getCarriereByEmployeId(String employeId);
/**
 * 
 * @param carriereId
 * @return
 */
CarriereResponse getCarriereById(String carriereId);
    

 }  



