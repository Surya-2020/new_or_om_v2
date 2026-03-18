package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.repository.criteria.DeliveryLocationCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public record DeliveryLocationCriteriaRepositoryImpl(EntityManager em) implements
    DeliveryLocationCriteriaRepository {

  @Override
  public List<DeliveryLocation> findAllByBrandIdAndQuery(
      long brandId, String query, boolean active) {

    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(DeliveryLocation.class);
    var root = cq.from(DeliveryLocation.class);

    return em.createQuery(cq.select(root)
                            .where(getPredicates(brandId, query, active, cb, root)
                                .toArray(new Predicate[0])))
             .getResultList();
  }

  private List<Predicate> getPredicates(long brandId, String query, boolean active,
      CriteriaBuilder cb, Root<DeliveryLocation> root) {
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    applySearchPredicates(query, cb, root, predicates);
    return predicates;
  }

  private void applySearchPredicates(String query, CriteriaBuilder cb, Root<DeliveryLocation> root,
      ArrayList<Predicate> predicates) {
    if (StringUtils.isNotBlank(query)) {
      var formatted = query.trim()
                           .toLowerCase();
      List<Predicate> orPredicates = new ArrayList<>();
      orPredicates.add(cb.like(
          cb.lower(root.get("tosKey")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("name")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("baumuster")), "%" + formatted + "%"
      ));

      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
    }

  }

  @Override
  public long countByTosKeyAndBaumusterAndBrandIdAndActive(String tosKey, String baumuster,
      long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(DeliveryLocation.class);
    var root = query.from(DeliveryLocation.class);
    return em.createQuery(query.select(root)
                               .where(cb.and(
                                   cb.equal(root.get("tosKey"), tosKey),
                                   cb.equal(root.get("baumuster"), baumuster),
                                   cb.equal(root.get("brand")
                                                .get("id"), brandId),
                                   cb.equal(root.get("active"), active))))
             .getResultList()
             .size();
  }

  @Override
  public long countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(long id, String tosKey, String baumuster, long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(DeliveryLocation.class);
    var root = query.from(DeliveryLocation.class);
    return em.createQuery(query.select(root)
                    .where(cb.and(
                            cb.notEqual(root.get("id"), id),
                            cb.equal(root.get("tosKey"), tosKey),
                            cb.equal(root.get("baumuster"), baumuster),
                            cb.equal(root.get("brand")
                                    .get("id"), brandId),
                            cb.equal(root.get("active"), active))))
            .getResultList()
            .size();
  }
}
