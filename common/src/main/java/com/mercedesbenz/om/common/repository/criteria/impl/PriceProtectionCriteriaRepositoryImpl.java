package com.mercedesbenz.om.common.repository.criteria.impl;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

import com.mercedesbenz.om.common.entity.PriceProtection;
import com.mercedesbenz.om.common.repository.criteria.PriceProtectionCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record PriceProtectionCriteriaRepositoryImpl(EntityManager em) implements PriceProtectionCriteriaRepository {

    @Override
    public List<PriceProtection> findAllByActiveEqualsAndBrandIdAndQuery(boolean active, long brandId, String query) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(PriceProtection.class);
        var root = cq.from(PriceProtection.class);

        return em.createQuery(cq.select(root)
                .where(getPredicates(brandId, query, active, cb, root).toArray(new Predicate[0]))).getResultList();
    }

    @Override
    public Optional<PriceProtection> findLatestByActiveEqualsAndBrandName(boolean active, String brandName) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(PriceProtection.class);

        var root = cq.from(PriceProtection.class);

        var predicates = cb.and(
                cb.equal(root.get("active"), active),
                cb.equal(root.get("brand").get("name"), brandName)
        );

        var query = cq.select(root).where(predicates)
                .orderBy(cb.desc(root.get("priceProtectionStart")));

        return em.createQuery(query)
                .getResultList()
                .stream()
                .findFirst();
    }

    private List<Predicate> getPredicates(long brandId, String query, boolean active, CriteriaBuilder cb, Root<PriceProtection> root) {
        var predicates = new ArrayList<Predicate>();
        predicates.add(cb.equal(root.get("brand").get("id"), brandId));
        predicates.add(cb.equal(root.get("active"), active));
        applySearchPredicates(query, cb, root, predicates);
        return predicates;
    }

    private void applySearchPredicates(String query, CriteriaBuilder cb, Root<PriceProtection> root, ArrayList<Predicate> predicates) {
        if (isNotBlank(query)) {
            var formatted = query.trim().toLowerCase();
            List<Predicate> orPredicates = new ArrayList<>();
            orPredicates.add(cb.like(
                    cb.function(
                            "to_char", String.class, root.get("priceProtectionStart"),
                            cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.function(
                            "to_char", String.class, root.get("priceProtectionEnd"),
                            cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.toString(root.get("priceProtectionPeriod").as(Character.class)),
                    "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.lower(root.get("referenceDate")), "%" + formatted + "%"
            ));

            predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
        }
    }
}
