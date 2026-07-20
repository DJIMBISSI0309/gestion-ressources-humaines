package com.hrm.ecorh.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import com.hrm.ecorh.dto.request.DemandeCongeSearchRequest;
import com.hrm.ecorh.entities.DemandeConge;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification JPA Criteria pour la recherche dynamique des demandes de congé.
 */
public class DemandeCongeSpecification {

    private DemandeCongeSpecification() {}

    public static Specification<DemandeConge> build(DemandeCongeSearchRequest req) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (hasText(req.getEmployeId())) {
                predicates.add(cb.equal(
                        root.get("employe").get("id"), req.getEmployeId()));
            }
            if (hasText(req.getEmployeMatricule())) {
                predicates.add(cb.equal(
                        root.get("employe").get("matricule"),
                        req.getEmployeMatricule()));
            }
            if (req.getTypeConge() != null) {
                predicates.add(cb.equal(
                        root.get("typeConge"), req.getTypeConge()));
            }
            if (req.getEtatConge() != null) {
                predicates.add(cb.equal(
                        root.get("etatConge"), req.getEtatConge()));
            }
            if (req.getDateDebutFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("dateDebut"), req.getDateDebutFrom()));
            }
            if (req.getDateDebutTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("dateDebut"), req.getDateDebutTo()));
            }
            if (hasText(req.getAnnee())) {
                predicates.add(cb.equal(
                        cb.function("YEAR", Integer.class, root.get("dateDebut")),
                        Integer.parseInt(req.getAnnee())));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}

