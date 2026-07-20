package com.hrm.ecorh.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CreateEmployeRequest;
import com.hrm.ecorh.dto.request.CreateResponsableRHRequest;
import com.hrm.ecorh.dto.request.EmployeSearchRequest;
import com.hrm.ecorh.dto.request.UpdateEmployeRequest;
import com.hrm.ecorh.dto.response.EmployeResponse;
import com.hrm.ecorh.dto.response.PagedResponse;
import com.hrm.ecorh.dto.response.ResponsableRHResponse;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;
import com.hrm.ecorh.specification.EmployeSpecification;



/**
 * Service métier principal du module Gestion du Personnel.
 *
 * Cas d'utilisation couverts (User Stories) :
 *  — ADMINISTRATEUR : créer / activer / désactiver un ResponsableRH
 *  — RESPONSABLE RH : créer / activer / désactiver / modifier un Employé
 *  — Upload de photo pour un Employé
 *  — Recherche dynamique + pagination
 */

 public interface PersonnelService {
 
  /**
   * cree un compte du responsable RH
   * @param request
   * @param ip
   * @param performedBy
   * @return
   */
  @PreAuthorize("hasAnyRole('ADMINISTRATEUR')")
  ResponsableRHResponse createResponsableRH(CreateResponsableRHRequest request,
                                                      String performedBy, String ip);

/**
 * Administrateur active un compte Responsable RH
 * @param id
 * @param ip
 * @param performedBy
 * @return
 * @throws BadRequestException
 * */ 
@PreAuthorize("hasAnyRole('ADMINISTRATEUR')")
  ResponsableRHResponse activateResponsableRH(String id, String performedBy, String ip); 
  /**
   * Administrateur desactive un compte Responsable RH
   * @param id
   * @param ip
   * @param performedBy
   * @return
   * @throws BadRequestException
   * */ 
  @PreAuthorize("hasAnyRole('ADMINISTRATEUR')")  
  ResponsableRHResponse desactivateResponsableRH(String id, String performedBy, String ip);  
  /**
   * Liste des comptes
   * @param page
   * @param size
   * @return
   *  */ 
  PagedResponse<ResponsableRHResponse> getAllResponsablesRH(int page, int size); 

  /**
   * 
   * @param id
   * @return
   */
  ResponsableRHResponse getResponsableRHById(String id);
  
  /**
   * Creer un compte Employe responsableRH
   * @param request
   * @param performedBy
   * @param ip
   * @return
   * @throws ConflictException
   */
  @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")  
  EmployeResponse createEmploye(CreateEmployeRequest request,
                                         String performedBy, String ip);



/**
 * Active un compte employe
 * @param id
 * @param performedBy
 * @param ip
 * @return
 * @throws BadRequestException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
EmployeResponse activateEmploye(String id, String performedBy, String ip);

/**
 * Desactive un compte employe
 * @param id
 * @param performedBy
 * @param ip
 * @return
 * @throws BadRequestException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
EmployeResponse desactivateEmploye(String id, String performedBy, String ip);

/**
 * Responsable RH modifie un compte employe
 * @param id
 * @param performedBy
 * @param request
 * @param ip
 * @return
 * @throws ConflictException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
EmployeResponse updateEmploye(String id, UpdateEmployeRequest request,
                                           String performedBy, String ip);

/**
 * Remplacement de la photo d'un employe
 * @param id
 * @param performedBy
 * @param photo
 * @param ip
 * @return
 * 
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
 public EmployeResponse uploadPhoto(String id, MultipartFile photo,

                                          String performedBy, String ip);

/**
 * Lecture
 * @param id
 * @return
 */
EmployeResponse getEmployeById(String id);
/**
 * Lecture
 * @param matricule
 * @return
 * @throws ResourceNotFoundException
 */
EmployeResponse getEmployeByMatricule(String matricule);
 /**
  * Recherche dynamique avec filtre
  *Utilise {@link EmployeSpecification} pour construire les prédicats JPA
  *@param req
  *@return
  * 
  */
   PagedResponse<EmployeResponse> searchEmployes(EmployeSearchRequest req);
 }
 