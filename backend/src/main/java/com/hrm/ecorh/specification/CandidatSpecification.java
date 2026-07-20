package com.hrm.ecorh.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import com.hrm.ecorh.dto.request.CandidatSearchRequest;
import com.hrm.ecorh.entities.Candidat;

/**
 * Specification JPA Criteria pour la recherche dynamique des candidats.
 * Chaque filtre renseigné est combiné en AND.
 */
public class CandidatSpecification {
    private CandidatSpecification() {}

    public static Specification<Candidat> build(CandidatSearchRequest req) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (hasText(req.getNom())) {
                predicates.add(cb.like(
                        cb.lower(root.get("nom")),
                        "%" + req.getNom().toLowerCase() + "%"));
            }
            if (hasText(req.getPrenom())) {
                predicates.add(cb.like(
                        cb.lower(root.get("prenom")),
                        "%" + req.getPrenom().toLowerCase() + "%"));
            }
            if (hasText(req.getPost())) {
                predicates.add(cb.like(
                        cb.lower(root.get("post")),
                        "%" + req.getPost().toLowerCase() + "%"));
            }
            if (hasText(req.getNiveauEtude())) {
                predicates.add(cb.like(
                        cb.lower(root.get("niveauEtude")),
                        "%" + req.getNiveauEtude().toLowerCase() + "%"));
            }
            if (hasText(req.getMatricule())) {
                predicates.add(cb.equal(root.get("matricule"), req.getMatricule()));
            }
            if (req.getStatut() != null) {
                predicates.add(cb.equal(root.get("statut"), req.getStatut()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
