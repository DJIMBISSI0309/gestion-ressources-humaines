package com.hrm.ecorh.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.dto.request.CandidatRequest;
import com.hrm.ecorh.dto.request.CandidatSearchRequest;
import com.hrm.ecorh.dto.request.FicheEntretienRequest;
import com.hrm.ecorh.dto.request.RendezVousRequest;
import com.hrm.ecorh.dto.request.UpdateCandidatRequest;
import com.hrm.ecorh.dto.request.UpdateRendezVousRequest;
import com.hrm.ecorh.dto.response.CandidatResponse;
import com.hrm.ecorh.dto.response.CandidatSummaryResponse;
import com.hrm.ecorh.dto.response.RendezVousResponse;
import com.hrm.ecorh.exception.ConflictException;
import com.hrm.ecorh.exception.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

public interface RecrutementService {

    /**
     * Creer une candidature
     * @param req
     * @param  performedBy
     * @param  httpReq
     * @return
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    CandidatResponse createCandidat(CandidatRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq);
    /**
     * Upload du CV d'un candidat
     * @param candidatId
     * @param file
     * @param performedBy
     * @param httpReq
     * @return
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    CandidatResponse uploadCv(String candidatId, MultipartFile file,
                                      String performedBy,
                                      HttpServletRequest httpReq);
    /**
     * Upload la lettre de motivation
     * @param candidatId
     * @param file
     * @param performedBy
     * @param httpReq
     * @return
     */
     @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    CandidatResponse uploadLettreMotivation(String candidatId,
                                                    MultipartFile file,
                                                    String performedBy,
                                                    HttpServletRequest httpReq);
    /**
     * Upload le diplome
     * @param candidatId
     * @param file
     * @param performedBy
     * @param httpReq
     * @return
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    CandidatResponse uploadDiplome(String candidatId, MultipartFile file,
                                           String performedBy,
                                           HttpServletRequest httpReq);
    
    /**
     * Modifier /changer de statut/ supprimer une candidature
     * @param candidatId
     * @param file
     * @param performedBy
     * @param httpReq
     * @return
     * @throws ConflictException
     */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
     CandidatResponse updateCandidat(String candidatId,
                                            UpdateCandidatRequest req,
                                            String performedBy,
                                            HttpServletRequest httpReq);
   /**
    * Supprimer 
    * @param candidatId
    * @param performedBy
     *@param httpReq
     *@return
    */
    @PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
    void deleteCandidat(String candidatId,
                                String performedBy,
                                HttpServletRequest httpReq);
   
/**
 * Plannifier un entretien
  * @param candidatId
  * @param req
  * @param performedBy
  * @param httpReq
  * @return
  * @throws ConflictException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
RendezVousResponse planifierRendezVous(String candidatId,
                                                   RendezVousRequest req,
                                                   String performedBy,
                                                   HttpServletRequest httpReq);
/**
 * Update rendez vous
  * @param candidatId
  * @param req
  *@param rdvId
  * @param performedBy
  * @param httpReq
  * @return
  * @throws ConflictException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
 RendezVousResponse updateRendezVous(String candidatId,
                                                String rdvId,
                                                UpdateRendezVousRequest req,
                                                String performedBy,
                                                HttpServletRequest httpReq);
/**
 * Annuler rendez vous
 * @param candidatId
 
 * @param rdvId
 * @param performedBy
 * @param httpReq
 * @return
 * @throws BadRequestException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
 RendezVousResponse annulerRendezVous(String candidatId, String rdvId,
                                                 String performedBy,
                                                 HttpServletRequest httpReq);
/**
 * Evaluer un candidat
 * @param candidatId
 
 * @param rdvId
 * @param req
 * @param performedBy
 * @param httpReq
 * @return
 * @throws BadRequestException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
RendezVousResponse evaluerCandidat(String candidatId,
                                               String rdvId,
                                               FicheEntretienRequest req,
                                               String performedBy,
                                               HttpServletRequest httpReq);
/**
 * Lecture
 * @param id
 * @return
 * @throws ResourceNotFoundException
 */
CandidatResponse getCandidatById(String id);

/**
 * 
 * @param req
 * @return 
 */
Page<CandidatSummaryResponse> searchCandidats(CandidatSearchRequest req);
/**
 * 
 * @param q
 * @param page
 * @param size
 * @return
 */
Page<CandidatSummaryResponse> fullTextSearch(String q, int page, int size);

/**
 * 
 * @return
 */
List<RendezVousResponse> getPlanningDuJour();
/**
 * 
 * @param from
 * @param to
 * @return
 * @throws BadRequestException
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
List<RendezVousResponse> getPlanning(LocalDate from, LocalDate to);
/**
 * 
 * @param candidatId
 * @param page
 * @param size
 * @reutrn 
 */
@PreAuthorize("hasAnyRole('RESPONSABLE_RH','ADMINISTRATEUR')")
Page<RendezVousResponse> getRendezVousCandidat(String candidatId,
                                                           int page, int size);
}
