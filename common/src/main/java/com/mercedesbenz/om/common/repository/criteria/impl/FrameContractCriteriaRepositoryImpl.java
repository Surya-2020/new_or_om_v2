package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.repository.criteria.FrameContractCriteriaRepository;
import com.mercedesbenz.om.common.util.YearUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public record FrameContractCriteriaRepositoryImpl(EntityManager em) implements FrameContractCriteriaRepository {

    @Override
    public List<FrameContract> findAllByBrandIdAndQuery(long brandId, String query, boolean active) {

        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(FrameContract.class);
        var root = cq.from(FrameContract.class);

        return em.createQuery(cq.select(root)
                        .where(getPredicates(brandId, query, active, cb, root)
                                .toArray(new Predicate[0])))
                .getResultList();
    }

    @Override
    public List<FrameContract> findAllByYearAndBrandIdAndActive(int year, long brandId, boolean active) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(FrameContract.class);
        var root = cq.from(FrameContract.class);

        var predicates = List.of(
                cb.equal(root.get("brand").get("id"), brandId),
                cb.greaterThanOrEqualTo(root.get("validFrom"), YearUtils.firstDayOfYear(year)),
                cb.lessThanOrEqualTo(root.get("validTo"), YearUtils.lastDayOfYear(year)),
                cb.equal(root.get("active"), active));

        return em.createQuery(cq.select(root)
                        .where(predicates.toArray(new Predicate[0])))
                .getResultList();
    }

    private List<Predicate> getPredicates(long brandId, String query, boolean active, CriteriaBuilder cb, Root<FrameContract> root) {
        var predicates = new ArrayList<Predicate>();
        predicates.add(cb.equal(root.get("brand").get("id"), brandId));
        predicates.add(cb.equal(root.get("active"), active));
        applySearchPredicates(query, cb, root, predicates);
        return predicates;
    }

    private void applySearchPredicates(String query, CriteriaBuilder cb, Root<FrameContract> root, ArrayList<Predicate> predicates) {
        if (StringUtils.isNotBlank(query)) {
            var formatted = query.trim().toLowerCase();
            List<Predicate> orPredicates = new ArrayList<>();
            orPredicates.add(cb.like(
                    cb.lower(root.get("frameContractName")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.function("to_char", String.class, root.get("validFrom"),
                            cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
            ));
            orPredicates.add(cb.like(
                    cb.function("to_char", String.class, root.get("validTo"),
                            cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
            ));

            predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
        }

    }

	@Override
	public long getCountByIdNotEqualsAndContractNumberAndValidityPeriodAndActive(Long id, String contractNumber, LocalDate validFrom,
                                                                   LocalDate validTo, boolean active) {
		var cb = em.getCriteriaBuilder();
		var query = cb.createQuery(FrameContract.class);
		var root = query.from(FrameContract.class);
        var andPredicates = new ArrayList<>();
        andPredicates.add(cb.equal(root.get("frameContractName"), contractNumber));
        andPredicates.add(cb.equal(root.get("validFrom"), validFrom));
        andPredicates.add(cb.equal(root.get("validTo"), validTo));
        andPredicates.add(cb.equal(root.get("active"), active));
        if(id != null) {
            andPredicates.add(cb.notEqual(root.get("id"), id));
        }
        var predicates = cb.and(andPredicates.toArray(new Predicate[0]));
		return em.createQuery(query.select(root).where(predicates)).getResultList().size();
	}

	@Override
	public long getCountByIdNotEqualsAndContractNumberAndValidityPeriodOverlappingAndActive(Long id, String contractNumber, LocalDate validFrom,
                                                                     LocalDate validTo, boolean active) {
		var cb = em.getCriteriaBuilder();
		var query = cb.createQuery(FrameContract.class);
		var root = query.from(FrameContract.class);
        var andPredicates = new ArrayList<>();
        andPredicates.add(cb.equal(root.get("frameContractName"), contractNumber));
        andPredicates.add(cb.or(
                cb.between(root.get("validFrom"), validFrom, validTo),
                cb.between(root.get("validTo"), validFrom, validTo),
                cb.and(
                        cb.lessThanOrEqualTo(root.get("validFrom"), validFrom),
                        cb.greaterThanOrEqualTo(root.get("validTo"), validTo)
                )
        ));
        andPredicates.add(cb.equal(root.get("active"), active));
        if(id != null) {
            andPredicates.add(cb.notEqual(root.get("id"), id));
        }
        var predicates = cb.and(andPredicates.toArray(new Predicate[0]));
		return em.createQuery(query.select(root).where(predicates)).getResultList().size();
	}
}
