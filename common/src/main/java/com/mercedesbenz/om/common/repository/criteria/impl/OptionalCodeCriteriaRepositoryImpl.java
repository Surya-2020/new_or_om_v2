package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.OptionalCode;
import com.mercedesbenz.om.common.repository.criteria.OptionalCodeCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public record OptionalCodeCriteriaRepositoryImpl(EntityManager em) implements OptionalCodeCriteriaRepository {

    @Override
    public List<OptionalCode> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<OptionalCode> cq = cb.createQuery(OptionalCode.class);
        Root<OptionalCode> root = cq.from(OptionalCode.class);

        return em.createQuery(cq.select(root)
                .where(getPredicates(brandId, query, active, cb, root).toArray(new Predicate[0]))).getResultList();
    }

    private List<Predicate> getPredicates(long brandId, String query, boolean active, CriteriaBuilder cb, Root<OptionalCode> root) {
        var predicates = new ArrayList<Predicate>();
        predicates.add(cb.equal(root.get("brand").get("id"), brandId));
        predicates.add(cb.equal(root.get("active"), active));
        applySearchPredicates(query, cb, root, predicates);
        return predicates;
    }

    private void applySearchPredicates(String query, CriteriaBuilder cb, Root<OptionalCode> root, ArrayList<Predicate> predicates) {
        if (isNotBlank(query)) {
            var formatted = query.trim().toLowerCase();
            List<Predicate> orPredicates = new ArrayList<>();
            orPredicates.add(cb.like(
                    cb.lower(root.get("mbOptionalCode")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.lower(root.get("bwfpsCode")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.lower(root.get("bwfpsCodeDescription")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.lower(root.get("baumuster")), "%" + formatted + "%"
            ));

            predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
        }
    }
}
