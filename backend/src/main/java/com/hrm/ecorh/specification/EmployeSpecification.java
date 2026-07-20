package com.hrm.ecorh.specification;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import com.hrm.ecorh.dto.request.EmployeSearchRequest;
import com.hrm.ecorh.entities.Employe;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification JPA pour la recherche dynamique des employés.
 * Chaque filtre n'est ajouté que s'il est renseigné dans la requête.
 */
public class EmployeSpecification {

    private EmployeSpecification() {}

    /**
     * Construit une {@link Specification} à partir des critères de recherche.
     *
     * @param req les paramètres de filtrage fournis par le client
     * @return Specification combinée avec AND sur tous les prédicats actifs
     */
    public static Specification<Employe> build(EmployeSearchRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(req.getNom())) {
                predicates.add(cb.like(
                    cb.lower(root.get("nom")),
                    "%" + req.getNom().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(req.getPrenom())) {
                predicates.add(cb.like(
                    cb.lower(root.get("prenom")),
                    "%" + req.getPrenom().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(req.getMatricule())) {
                predicates.add(cb.like(
                    cb.lower(root.get("matricule")),
                    "%" + req.getMatricule().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(req.getPost())) {
                predicates.add(cb.like(
                    cb.lower(root.get("post")),
                    "%" + req.getPost().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(req.getCin())) {
                predicates.add(cb.equal(root.get("cin"), req.getCin()));
            }

            if (req.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), req.getIsActive()));
            }

            if (req.getDateNaissanceFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                    root.get("dateNaissance"), req.getDateNaissanceFrom()
                ));
            }

            if (req.getDateNaissanceTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                    root.get("dateNaissance"), req.getDateNaissanceTo()
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
