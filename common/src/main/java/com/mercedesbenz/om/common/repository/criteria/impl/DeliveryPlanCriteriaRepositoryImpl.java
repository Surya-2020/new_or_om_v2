package com.mercedesbenz.om.common.repository.criteria.impl;

import static com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus.APPROVED;
import static com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus.CHANGED;
import static com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus.SENT;

import com.mercedesbenz.om.common.entity.DeliveryPlan;
import com.mercedesbenz.om.common.entity.enumerated.DeliveryPlanStatus;
import com.mercedesbenz.om.common.repository.criteria.DeliveryPlanCriteriaRepository;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record DeliveryPlanCriteriaRepositoryImpl(EntityManager em,
                                                 ApplicationContextUtil applicationContextUtil) implements
    DeliveryPlanCriteriaRepository {

  private static final Set<DeliveryPlanStatus> EXTERNAL_STATUSES = Set.of(SENT, APPROVED, CHANGED);

  @Override
  public Optional<DeliveryPlan> findLatestVersionByYearAndBrandId(int year, long brandId) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(DeliveryPlan.class);

    var root = cq.from(DeliveryPlan.class);

    var subCQ = cq.subquery(Long.class);
    var subRoot = subCQ.from(DeliveryPlan.class);

    var subPredicates = new ArrayList<Predicate>();
    subPredicates.add(cb.equal(subRoot.get("brand")
                                      .get("id"), brandId));
    subPredicates.add(cb.equal(subRoot.get("year"), year));

    if (applicationContextUtil.isExternalApp()) {
      subPredicates.add(subRoot.get("status")
                               .in(EXTERNAL_STATUSES));
    }

    subCQ.select(cb.max(subRoot.get("id")))
         .where(subPredicates.toArray(subPredicates.toArray(new Predicate[0])))
         .groupBy(subRoot.get("year"), subRoot.get("brand")
                                              .get("id"));

    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("year"), year));
    predicates.add(cb.in(root.get("id"))
                     .value(subCQ));

    return em.createQuery(cq.select(root)
                            .where(predicates.toArray(new Predicate[0])))
             .setMaxResults(1)
             .getResultList()
             .stream()
             .findFirst();
  }

  @Override
  public Optional<DeliveryPlan> findPreviousApprovedVersionByYearAndBrandId(int year,
      long brandId) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(DeliveryPlan.class);

    var root = cq.from(DeliveryPlan.class);

    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("year"), year));
    predicates.add(root.get("status")
                       .in(APPROVED));
    return em.createQuery(cq.select(root)
                            .where(predicates.toArray(new Predicate[0]))
                            .orderBy(cb.desc(root.get("approvalDate"))))
             .getResultList()
             .stream()
             .skip(1)
             .findFirst();
  }

  @Override
  public List<DeliveryPlan> findByYearAndVersionAndCustomerNumber(int year, Long version,
      String customerNumber) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(DeliveryPlan.class);

    var root = cq.from(DeliveryPlan.class);

    var subCQ = cq.subquery(Long.class);
    var subRoot = subCQ.from(DeliveryPlan.class);

    var subPredicates = new ArrayList<Predicate>();
    subPredicates.add(cb.equal(subRoot.get("brand")
                                      .get("customerNumber"), customerNumber));
    subPredicates.add(cb.equal(subRoot.get("year"), year));

    subCQ.select(cb.max(subRoot.get("id")))
         .where(subPredicates.toArray(subPredicates.toArray(new Predicate[0])))
         .groupBy(subRoot.get("year"), subRoot.get("brand")
                                              .get("id"));

    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("customerNumber"), customerNumber));
    predicates.add(cb.equal(root.get("year"), year));

    predicates.add(Objects.nonNull(version) ?
        cb.equal(root.get("id"), version) :
        cb.in(root.get("id"))
          .value(subCQ));

    return em.createQuery(
                 cq.select(root)
                   .where(cb.and(predicates.toArray(new Predicate[0]))))
             .getResultList();
  }

  @Override
  public List<DeliveryPlan> findAllVersionsByYearAndBrandId(int year, long brandId) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(DeliveryPlan.class);

    var root = cq.from(DeliveryPlan.class);

    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("year"), year));

    if (applicationContextUtil.isExternalApp()) {
      predicates.add(root.get("status")
                         .in(EXTERNAL_STATUSES));
    }

    return em.createQuery(cq.select(root)
                            .where(predicates.toArray(new Predicate[0]))
                            .orderBy(cb.desc(root.get("id"))))
             .getResultList();
  }
}
