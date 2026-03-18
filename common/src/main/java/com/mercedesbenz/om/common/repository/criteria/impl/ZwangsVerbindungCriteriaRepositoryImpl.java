package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.repository.criteria.ZwangsVerbindungCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.mercedesbenz.om.common.util.OmConstants.WILDCARD;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public record ZwangsVerbindungCriteriaRepositoryImpl(EntityManager em) implements
    ZwangsVerbindungCriteriaRepository {

  @Override
  public List<ZwangsVerbindung> findAllByActiveEqualsAndBrandIdAndMbCodeIsNullAndQuery(
      boolean active, long brandId, String query) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<ZwangsVerbindung> cq = cb.createQuery(ZwangsVerbindung.class);
    Root<ZwangsVerbindung> root = cq.from(ZwangsVerbindung.class);

    return em.createQuery(cq.select(root)
            .where(getPredicates(brandId, query, active, cb, root).toArray(new Predicate[0])))
        .getResultList();
  }

  private List<Predicate> getPredicates(long brandId, String query, boolean active,
      CriteriaBuilder cb, Root<ZwangsVerbindung> root) {
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand").get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.isNull(root.get("mbCode")));
    applySearchPredicates(query, cb, root, predicates);
    return predicates;
  }

  private void applySearchPredicates(String query, CriteriaBuilder cb, Root<ZwangsVerbindung> root,
      ArrayList<Predicate> predicates) {
    if (isNotBlank(query)) {
      var formatted = query.trim().toLowerCase();
      List<Predicate> orPredicates = new ArrayList<>();
      orPredicates.add(cb.like(
          cb.lower(root.get("abhCode")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("abhType")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("baumuster")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(cb.toString(root.get("abhPrice").as(Character.class))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(cb.toString(root.get("abhPriceExc").as(Character.class))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(cb.toString(root.get("regieprice").as(Character.class))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("bwCode")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("bwfpsCodeDescription")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("abhPartner")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("abhId")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("abhCodeLF")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("address")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("offerNumber")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("offerDate"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("offerValidFrom"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("offerValidTo"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("purchaseNumber")), "%" + formatted + "%"
      ));

      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
    }
  }

  @Override
  public List<ZwangsVerbindung> findAllByActiveAndOfferValidToLessThan(boolean active,
      LocalDate date) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(ZwangsVerbindung.class);

    var root = cq.from(ZwangsVerbindung.class);

    var predicates = cb.and(
        cb.equal(root.get("active"), active),
        cb.lessThan(root.get("offerValidTo"), date));

    var query = cq.select(root)
        .where(predicates);

    return em.createQuery(query)
        .getResultList();
  }

  @Override
  public List<ZwangsVerbindung> findAllByBodyBuilderCriteria(List<String> legacyCodeFiveOrderCodes,
      boolean active, AbhType abhType,
      String baumuster, LocalDate requestedDeliveryDate) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(ZwangsVerbindung.class);
    var root = cq.from(ZwangsVerbindung.class);

    var predicates = cb.and(
        root.get("abhCode").in(legacyCodeFiveOrderCodes),
        cb.equal(root.get("active"), active),
        cb.equal(root.get("abhType"), abhType),
        cb.or(
            cb.equal(root.get("baumuster"), WILDCARD),
            cb.like(cb.literal(baumuster.toLowerCase()), cb.concat(cb.lower(root.get("baumuster")), "%"))
        ),
        cb.isTrue(root.get("orderAvailable")),
        cb.between(cb.literal(requestedDeliveryDate), root.get("offerValidFrom"),
            root.get("offerValidTo"))
    );

    return em.createQuery(cq.select(root)
        .where(predicates)).getResultList();
  }
}
