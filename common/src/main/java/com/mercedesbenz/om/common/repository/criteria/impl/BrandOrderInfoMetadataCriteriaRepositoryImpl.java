package com.mercedesbenz.om.common.repository.criteria.impl;//package com.mercedesbenz.om.common.repository.criteria.impl;

import com.mercedesbenz.om.common.entity.OrderCommercialInfo;
import com.mercedesbenz.om.common.entity.OrderCustomerInfo;
import com.mercedesbenz.om.common.entity.OrderFinalDispatchInfo;
import com.mercedesbenz.om.common.entity.OrderIndicationOfDeliveryDate;
import com.mercedesbenz.om.common.entity.OrderCountryInfo;
import com.mercedesbenz.om.common.repository.criteria.BrandOrderInfoMetadataCriteriaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.util.List;

public record BrandOrderInfoMetadataCriteriaRepositoryImpl(EntityManager em) implements BrandOrderInfoMetadataCriteriaRepository {

  @Override
  public List<OrderCountryInfo> findAllCountryInfoByLanguageCode(String languageCode) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<OrderCountryInfo> cr = cb.createQuery(OrderCountryInfo.class);
    Root<OrderCountryInfo> root = cr.from(OrderCountryInfo.class);
    cr.select(root).where(cb.equal(root.get("languageCode"),languageCode));
    cr.orderBy(cb.asc(root.get("id")));
    return em.createQuery(cr).getResultList();
  }

  @Override
  public List<OrderCustomerInfo> findAllCustomerInfoByLanguageCode(String languageCode) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<OrderCustomerInfo> cr = cb.createQuery(OrderCustomerInfo.class);
    Root<OrderCustomerInfo> root = cr.from(OrderCustomerInfo.class);
    cr.select(root).where(cb.equal(root.get("languageCode"),languageCode));
    cr.orderBy(cb.asc(root.get("id")));
    return em.createQuery(cr).getResultList();
  }

  @Override
  public List<OrderCommercialInfo> findAllCommercialInfoByLanguageCode(String languageCode) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<OrderCommercialInfo> cr = cb.createQuery(OrderCommercialInfo.class);
    Root<OrderCommercialInfo> root = cr.from(OrderCommercialInfo.class);
    cr.select(root).where(cb.equal(root.get("languageCode"),languageCode));
    cr.orderBy(cb.asc(root.get("id")));
    return em.createQuery(cr).getResultList();
  }

  @Override
  public List<OrderFinalDispatchInfo> findAllFinalDispatchInfoByLanguageCode(String languageCode) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<OrderFinalDispatchInfo> cr = cb.createQuery(OrderFinalDispatchInfo.class);
    Root<OrderFinalDispatchInfo> root = cr.from(OrderFinalDispatchInfo.class);
    cr.select(root).where(cb.equal(root.get("languageCode"),languageCode));
    cr.orderBy(cb.asc(root.get("id")));
    return em.createQuery(cr).getResultList();
  }

  @Override
  public List<OrderIndicationOfDeliveryDate> findAllOrderIndicationInfoByLanguageCode(String languageCode) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<OrderIndicationOfDeliveryDate> cr = cb.createQuery(OrderIndicationOfDeliveryDate.class);
    Root<OrderIndicationOfDeliveryDate> root = cr.from(OrderIndicationOfDeliveryDate.class);
    cr.select(root).where(cb.equal(root.get("languageCode"),languageCode));
    cr.orderBy(cb.asc(root.get("id")));
    return em.createQuery(cr).getResultList();
  }
}
