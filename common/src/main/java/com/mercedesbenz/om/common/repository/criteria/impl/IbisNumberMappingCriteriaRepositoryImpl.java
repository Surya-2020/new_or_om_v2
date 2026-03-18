package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.IbisNumberMapping;
import com.mercedesbenz.om.common.repository.criteria.IbisNumberMappingCriteriaRepository;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

public record IbisNumberMappingCriteriaRepositoryImpl(EntityManager em) implements IbisNumberMappingCriteriaRepository {

    @Override
    public List<IbisNumberMapping> findActiveByIbisNumberMatchCriteria(String ecktype, LocalDate orderDate, long brandId, boolean active) {

        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(IbisNumberMapping.class);

        var root = cq.from(IbisNumberMapping.class);

        var predicates = cb.and(
                cb.equal(root.get("brand").get("id"), brandId),
                cb.equal(root.get("active"), active),
                cb.equal(root.get("portfolioModelName"), ecktype),
                cb.greaterThan(root.get("vehiclesLeft"), 0),
                cb.lessThanOrEqualTo(root.get("validFrom"), orderDate),
                cb.greaterThanOrEqualTo(root.get("validTo"), orderDate));

        return em.createQuery(
                cq.select(root)
                        .where(predicates).orderBy(cb.asc(root.get("createdDate")))).getResultList();

    }

    @Override
    public List<IbisNumberMapping> findAllAvailableByBrand(boolean active, String brandName) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(IbisNumberMapping.class);
        var root = cq.from(IbisNumberMapping.class);

        var predicates = cb.and(
                cb.equal(root.get("brand").get("name"), brandName),
                cb.equal(root.get("active"), active),
                cb.greaterThan(root.get("vehiclesLeft"), 0));

        return em.createQuery(cq.select(root)
                        .where(predicates)
                        .orderBy(cb.asc(root.get("createdDate"))))
                .getResultList();
    }

}
