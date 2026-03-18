package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.OrderRequestValidation;
import com.mercedesbenz.om.common.repository.criteria.OrderRequestValidationCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public record OrderRequestValidationCriteriaRepositoryImpl(
        EntityManager em) implements OrderRequestValidationCriteriaRepository {

    @Override
    public List<OrderRequestValidation> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(OrderRequestValidation.class);
        var root = cq.from(OrderRequestValidation.class);

        return em.createQuery(cq.select(root)
                .where(getPredicates(brandId, query, active, cb, root).toArray(new Predicate[0]))).getResultList();
    }

    private List<Predicate> getPredicates(long brandId, String query, boolean active, CriteriaBuilder cb, Root<OrderRequestValidation> root) {
        var predicates = new ArrayList<Predicate>();
        predicates.add(cb.equal(root.get("active"), active));
        predicates.add(cb.equal(root.get("brand").get("id"), brandId));
        applySearchPredicates(query, cb, root, predicates);
        return predicates;
    }

    private void applySearchPredicates(String query, CriteriaBuilder cb, Root<OrderRequestValidation> root, ArrayList<Predicate> predicates) {
        if (isNotBlank(query)) {
            var formatted = query.trim().toLowerCase();
            List<Predicate> orPredicates = new ArrayList<>();
            orPredicates.add(cb.like(
                    cb.lower(root.get("range")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.toString(root.get("requestedDeliveryLeadTime").as(Character.class)), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.toString(root.get("buildabilityCheckLeadTime").as(Character.class)), "%" + formatted + "%"
            ));

            predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
        }
    }
}
