package com.mercedesbenz.om.common.repository.criteria.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;

import com.mercedesbenz.om.common.dto.OrderExportDto;
import com.mercedesbenz.om.common.dto.page.FilterDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderConfirmationStatus;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.Color;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.enumeration.OrderAmendStatus;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiCompleteContentHolder;
import com.mercedesbenz.om.common.export.model.SalesOrderKpiMonthlyContentHolder;
import com.mercedesbenz.om.common.repository.criteria.OrderCriteriaRepository;
import com.mercedesbenz.om.common.repository.projection.CountPerMonthProjection;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.util.PageableRequestUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public record OrderCriteriaRepositoryImpl(EntityManager em,
                                          ApplicationContextUtil applicationContextUtil) implements
    OrderCriteriaRepository {

  private static final String YEAR = "YEAR";
  private static final String MONTH = "MONTH";

  @Override
  public Page<Order> findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(
      boolean active, String externalReferenceNumber, boolean visible, String customerNumber,
      Pageable pageable) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Order.class);

    var root = cq.from(Order.class);

    var result = em.createQuery(
                       cq.select(root)
                         .where(getPredicates(active, externalReferenceNumber, visible, customerNumber, cb, root)
                             .toArray(new Predicate[0]))
                         .orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb)))
                   .setFirstResult((int) pageable.getOffset())
                   .setMaxResults(pageable.getPageSize())
                   .getResultList();

    var countQuery = cb.createQuery(Long.class);
    var rootCount = countQuery.from(Order.class);

    var count = 0L;
    if (!result.isEmpty()) {
      count = em.createQuery(countQuery.select(
                                           cb.countDistinct(rootCount.get("id")))
                                       .where(
                                           getPredicates(active, externalReferenceNumber, visible,
                                               customerNumber, cb, rootCount)
                                               .toArray(new Predicate[0])))
                .getSingleResult();
    }

    return new PageImpl<>(result, pageable, count);
  }

  @Override
  public List<Order> findAllActiveByExternalReferenceNumberAndBrandCustomerNumberAndVisible(
      boolean active, String externalReferenceNumber, boolean visible, String customerNumber) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Order.class);

    var root = cq.from(Order.class);

    return em.createQuery(
                 cq.select(root)
                   .where(getPredicates(active, externalReferenceNumber, visible, customerNumber, cb, root)
                       .toArray(new Predicate[0])))
             .getResultList();
  }

  @Override
  public List<Long> fetchIdsByBrandIdAndQuery(long brandId, String query, boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Long.class);
    var root = cq.from(Order.class);

    return em.createQuery(cq.select(root.get("id"))
                            .where(predicates(brandId, query, active, cb, root, null)
                                .toArray(new Predicate[0])))
             .getResultList();
  }


  @Override
  public List<SalesOrderKpiCompleteContentHolder> findKpiOrders() {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(SalesOrderKpiCompleteContentHolder.class);

    var isExternal = applicationContextUtil.isExternalApp();
    var root = cq.from(Order.class);

    Join<Order, Brand> brandJoin = root.join("brand");
    Join<Brand, Organization> organizationJoin = brandJoin.join("organization");
    Join<Order, OrderStatus> statusJoin = root.join("status");

    Subquery<String> subquery = cq.subquery(String.class);
    Root<Country> countryRoot = subquery.from(Country.class);
    subquery.select(countryRoot.get("enCountryName"))
            .where(cb.equal(countryRoot.get("countryCode"), root.get("consumingMarket")));

    return em.createQuery(cq.multiselect(
                                cb.function("date_part", Integer.class, cb.literal("YEAR"), root.get("createdDate")),
                                cb.function("date_part", Integer.class, cb.literal("MONTH"), root.get("createdDate")),
                                statusJoin.get(isExternal ? "externalColor" : "color"),
                                statusJoin.get(isExternal ? "externalDescription" : "description"),
                                organizationJoin.get("organizationLevel"),
                                brandJoin.get("name"),
                                subquery.alias("countryName"),
                                cb.count(root)
                            )
                            .groupBy(
                                cb.function("date_part", Integer.class, cb.literal("YEAR"),
                                    root.get("createdDate")),
                                cb.function("date_part", Integer.class, cb.literal("MONTH"),
                                    root.get("createdDate")),
                                statusJoin.get(isExternal ? "externalColor" : "color"),
                                statusJoin.get(isExternal ? "externalDescription" : "description"),
                                organizationJoin.get("organizationLevel"),
                                brandJoin.get("name"),
                                subquery
                            )
                            .orderBy(
                                    cb.asc(
                                            cb.function("date_part", Integer.class, cb.literal("YEAR"), root.get("createdDate"))
                                    ),
                                    cb.asc(organizationJoin.get("organizationLevel")),
                                    cb.asc(brandJoin.get("name")),
                                    cb.asc(
                                            cb.function("date_part", Integer.class, cb.literal("MONTH"), root.get("createdDate"))
                                    ),
                                    cb.asc(subquery)
                            ))
             .getResultList();
  }

  @Override
  public List<CountPerMonthProjection> countAllByBaumusterAndNstAndBrandIdAndColorAndPdi(
      String baumuster, String nst, long brandId, String color, int year) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(CountPerMonthProjection.class);

    var root = cq.from(Order.class);

    return em.createQuery(cq.select(
                                cb.construct(CountPerMonthProjection.class,
                                    cb.function("date_part",
                                        Integer.class,
                                        cb.literal(MONTH),
                                        root.get("pdi")),
                                    cb.count(root)))
                            .where(cb.equal(root.get("brand")
                                                .get("id"), brandId),
                                cb.equal(root.get("baumuster"), baumuster),
                                cb.equal(root.get("nst"), nst),
                                cb.like(cb.toString(root.get("vehicleConfiguration")
                                            .as(Character.class)), "%" + color + "%"),
                                cb.isNotNull(root.get("pdi")),
                                cb.equal(cb.function("date_part",
                                    Integer.class,
                                    cb.literal(YEAR),
                                    root.get("pdi")), year))
                            .groupBy(cb.function("date_part",
                                Integer.class,
                                cb.literal(MONTH),
                                root.get("pdi"))))
             .getResultList();
  }

  @Override
  public Page<Order> findAllByBrandIdInAndQueryAndActive(long brandId,
      PageableRequest pageableRequest, boolean active, OrderAmendStatus amendStatus, List<Integer> activeFreezePoints) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Order.class);
    var root = cq.from(Order.class);
    Join<Order, OrderStatus> statusJoin = root.join("status", JoinType.INNER);
    Join<Order, OrderConfirmationStatus> confirmationStatusJoin = root.join("orderConfirmationStatus", JoinType.LEFT);

    var requestedSort = pageableRequest.getSorting();
    boolean isStatus = Optional.ofNullable(requestedSort)
                           .map(SortDto::getField)
                           .map(field -> Set.of("status", "description", "color", "externalDescription", "externalColor")
                                            .contains(field))
                           .orElse(false);
    
    boolean isConfirmationStatus = Optional.ofNullable(requestedSort)
			.map(SortDto::getField)
			.map(field -> "confirmationStatus".equals(field))
			.orElse(false);


    var sort = Optional.ofNullable(requestedSort)
                       .map(rs -> rs.isOrder() ?
                           Sort.by(rs.getField())
                               .ascending() :
                           Sort.by(rs.getField())
                               .descending())
                       .orElse(Sort.by("createdDate")
                                   .descending());

    var search = pageableRequest.getSearchValue();
    var filters = pageableRequest.getFiltering();
    var predicates = predicates(brandId, search, active, cb, root, confirmationStatusJoin);
    predicates.add(amendmentPredicate(amendStatus, activeFreezePoints, cb, root));
    predicates.addAll(filterPredicates(filters, cb, root));

    var pageable = pageableRequest.getPageable();
    var pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

    var result = em.createQuery(
                       cq.select(root)
                         .where(predicates.toArray(new Predicate[0]))
                         .orderBy(QueryUtils.toOrders(sort, isStatus ? statusJoin :  (isConfirmationStatus ? confirmationStatusJoin : root), cb)))
                   .setFirstResult((int) pageRequest.getOffset())
                   .setMaxResults(pageRequest.getPageSize())
                   .getResultList();

    var countQuery = cb.createQuery(Long.class);
    var rootCount = countQuery.from(Order.class);

    var countPredicates = predicates(brandId, search, active, cb, rootCount, null);
    countPredicates.add(amendmentPredicate(amendStatus,activeFreezePoints, cb, rootCount));
    countPredicates.addAll(filterPredicates(filters, cb, rootCount));

    var count = 0L;
    count = em.createQuery(countQuery.select(
                                         cb.countDistinct(rootCount.get("id")))
                                     .where(countPredicates.toArray(new Predicate[0])))
              .getSingleResult();

    return new PageImpl<>(result, pageRequest, count);
  }

  private Predicate amendmentPredicate(OrderAmendStatus amendStatus, List<Integer> activeFreezePoints, CriteriaBuilder cb, Root<Order> root){
    if(!activeFreezePoints.isEmpty() && OrderAmendStatus.AMENDABLE.equals(amendStatus))
      return cb.greaterThanOrEqualTo(root.get("changeabilityDate"), LocalDate.now().plusDays(Collections.min(activeFreezePoints)));
//  Condition for non-amendable orders, commenting as it's not required now
//    if(!activeFreezePoints.isEmpty() && OrderAmendStatus.NON_AMENDABLE.equals(amendStatus))
//      return cb.lessThan(root.get("changeabilityDate"), LocalDate.now().plusDays(Collections.min(activeFreezePoints)));
    return cb.conjunction();
  }

  @Override
  public List<Order> findAllByIbisNumberMappingCriteria(String brandName, boolean active,
      Color statusColor) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Order.class);

    var root = cq.from(Order.class);
    var predicates = cb.and(
        cb.equal(root.get("brand")
                     .get("name"), brandName),
        cb.equal(root.get("active"), active),
        cb.isTrue(root.get("isLeasing")),
        cb.isNull(root.get("ibisNumber")),
        cb.or(cb.isFalse(root.get("pkw")), cb.isNull(root.get("pkw"))),
        cb.notEqual(root.get("status")
                        .get("color"), statusColor));

    return em.createQuery(
                 cq.select(root)
                   .where(predicates)
                   .orderBy(cb.asc(root.get("createdDate"))))
             .getResultList();
  }

  private List<Predicate> getPredicates(boolean active, String externalReferenceNumber,
      boolean visible, String customerNumber, CriteriaBuilder cb, Root<Order> root) {
    var predicates = new ArrayList<Predicate>();

    if (StringUtils.isNotBlank(externalReferenceNumber)) {
      predicates.add(cb.equal(root.get("externalReferenceNumber"), externalReferenceNumber));
    }
    predicates.add(cb.equal(root.get("brand")
                                .get("customerNumber"), customerNumber));
    predicates.add(cb.equal(root.get("visible"), visible));
    predicates.add(cb.equal(root.get("active"), active));

    return predicates;
  }
  
  private List<Predicate> predicates(long brandId, String query, boolean active, CriteriaBuilder cb,
      Root<Order> root, Join<Order, OrderConfirmationStatus> confirmationStatusJoin) {
    var isExternalApp = applicationContextUtil.isExternalApp();
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    if (isExternalApp) {
      predicates.add(cb.equal(root.get("visible"), true));
    }

    searchPredicates(query, cb, root, predicates, isExternalApp, confirmationStatusJoin);

    return predicates;
  }

  private List<Predicate> filterPredicates(List<FilterDto> filters, CriteriaBuilder cb,
      Root<Order> root) {
    var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    ZoneId zone = ZoneId.of(OmConstants.BERLIN_TIMEZONE);
    var predicates = new ArrayList<Predicate>();

    filters.forEach(filter -> {
      var isStatus = Set.of("color",
                            "externalColor",
                            "description",
                            "externalDescription")
                        .contains(filter.getColumn());
      var isConfirmationStatus = "confirmationStatus".equals(filter.getColumn());

      if (CollectionUtils.isNotEmpty(filter.getValues())) {
        var orConditions = filter.getValues()
                                 .stream()
                                 .map(value -> {
                                   if (StringUtils.containsIgnoreCase(filter.getColumn(), "Date")) {
                                     var fromDate = LocalDate.parse(value.substring(0, 10),
                                         formatter);
                                     var toDate = LocalDate.parse(value.substring(13, 23),
                                         formatter);                                     
                                     var dateRangeFrom = fromDate.atStartOfDay(zone);
                                     var dateRangeTo = toDate.atTime(LocalTime.MAX)
                                                                       .atZone(zone);
                                     var dateCondition ="requestedDeliveryDateFrom".equals(filter.getColumn()) ?
                                        	 cb.between(root.get(filter.getColumn()), fromDate,
                                        			 toDate) : cb.between(root.get(filter.getColumn()), dateRangeFrom,
                                                    		 dateRangeTo);                                     
                                     return dateCondition;
                                   } else {
                                	   if (isConfirmationStatus) {
                                           return cb.equal(
                                               root.get("orderConfirmationStatus")
                                                   .get("confirmationStatus")
                                                   .as(String.class), value);
                                         }
                                     return cb.equal(isStatus ?
                                         root.get("status")
                                             .get(filter.getColumn()) :
                                         root.get(filter.getColumn())
                                             .as(String.class), value);
                                   }
                                 })
                                 .toList();

        predicates.add(cb.or(orConditions.toArray(new Predicate[0])));
      }
    });

    return predicates;
  }

  private void searchPredicates(String query, CriteriaBuilder cb, Root<Order> root,
      List<Predicate> predicates, boolean isExternalApp, Join<Order, OrderConfirmationStatus> confirmationStatusJoin) {
    if (StringUtils.isNotBlank(query)) {
      var formatted = query.trim()
                           .toLowerCase();
      var orPredicates = new ArrayList<Predicate>();
      var colorField = isExternalApp ? "externalColor" : "color";
      var descriptionField = isExternalApp ? "externalDescription" : "description";

      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("createdDate"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("number")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("externalOrderId")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("baumuster")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("nst")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("customerModelName")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("salesReferenceName")), "%" + formatted + "%"
      ));

      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("calculatedProductionDateTo"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("invoiceDate"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("changeabilityDate"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("cancellationDate"),
              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, cb.function("timezone", String.class,
                  cb.literal("UTC+2"), root.get("lastModifiedDate")),
              cb.literal("dd.MM.yyyy HH24:MI")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.concat(cb.concat(cb.function(
                  "to_char", String.class, root.get("requestedDeliveryDateFrom"),
                  cb.literal("dd.MM.yyyy")), " - "),
              cb.function(
                  "to_char", String.class, root.get("requestedDeliveryDateTo"),
                  cb.literal("dd.MM.yyyy"))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("internalComment")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("status")
                       .get(colorField)
                       .as(String.class)), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(root.get("status")
                       .get(descriptionField)), "%" + formatted + "%"
      ));
      if (confirmationStatusJoin != null) {
          orPredicates.add(cb.like(
              cb.lower(cb.coalesce(confirmationStatusJoin.get("confirmationStatus"), "")), 
              "%" + formatted + "%"
          ));
      }
      Optional.ofNullable(configuredCodesPredicate(formatted, cb, root))
              .ifPresent(codesPredicate ->
                  orPredicates.add(
                      cb.and(isOrangeConfigChangedPredicate(cb, root), codesPredicate)));

      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
    }
  }
  
  private void searchPredicates(String query, CriteriaBuilder cb, Root<Order> root,
	      List<Predicate> predicates, boolean isExternalApp) {
	    if (StringUtils.isNotBlank(query)) {
	      var formatted = query.trim()
	                           .toLowerCase();
	      var orPredicates = new ArrayList<Predicate>();
	      var colorField = isExternalApp ? "externalColor" : "color";
	      var descriptionField = isExternalApp ? "externalDescription" : "description";

	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, root.get("createdDate"),
	              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("number")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("externalOrderId")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("baumuster")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("nst")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("customerModelName")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("salesReferenceName")), "%" + formatted + "%"
	      ));

	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, root.get("calculatedProductionDateTo"),
	              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, root.get("invoiceDate"),
	              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, root.get("changeabilityDate"),
	              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, root.get("cancellationDate"),
	              cb.literal("dd.MM.yyyy")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.function(
	              "to_char", String.class, cb.function("timezone", String.class,
	                  cb.literal("UTC+2"), root.get("lastModifiedDate")),
	              cb.literal("dd.MM.yyyy HH24:MI")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.concat(cb.concat(cb.function(
	                  "to_char", String.class, root.get("requestedDeliveryDateFrom"),
	                  cb.literal("dd.MM.yyyy")), " - "),
	              cb.function(
	                  "to_char", String.class, root.get("requestedDeliveryDateTo"),
	                  cb.literal("dd.MM.yyyy"))), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("internalComment")), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("status")
	                       .get(colorField)
	                       .as(String.class)), "%" + formatted + "%"
	      ));
	      orPredicates.add(cb.like(
	          cb.lower(root.get("status")
	                       .get(descriptionField)), "%" + formatted + "%"
	      ));
//	      orPredicates.add(cb.like(
//	    		    cb.lower(cb.coalesce(
//	    		        root.get("orderConfirmationStatus").get("confirmationStatus"), 
//	    		        ""
//	    		    )), 
//	    		    "%" + formatted + "%"
//	    		));
	      Optional.ofNullable(configuredCodesPredicate(formatted, cb, root))
	              .ifPresent(codesPredicate ->
	                  orPredicates.add(
	                      cb.and(isOrangeConfigChangedPredicate(cb, root), codesPredicate)));

	      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
	    }
	  }


  private Predicate isOrangeConfigChangedPredicate(CriteriaBuilder cb, Root<Order> root) {
    return cb.equal(root.get("status")
                        .get("state")
                        .as(String.class), StatusState.CONFIG_CHANGED.name());
  }

  private Predicate configuredCodesPredicate(String formatted, CriteriaBuilder cb,
      Root<Order> root) {
    var addedCodes = new ArrayList<String>();
    var removedCodes = new ArrayList<String>();

    for (String code : formatted.split(",")) {
      code = code.trim();
      if (code.startsWith("+")) {
        addedCodes.add(code.substring(1));
      } else if (code.startsWith("-")) {
        removedCodes.add(code.substring(1));
      }
    }

    Predicate finalPredicate = null;

    if (!addedCodes.isEmpty() || !removedCodes.isEmpty()) {
      var addedPredicate = constructPredicate(addedCodes, "addedOptions", cb, root);
      var removedPredicate = constructPredicate(removedCodes, "removedOptions", cb, root);

      if (addedPredicate != null && removedPredicate != null) {
        finalPredicate = cb.and(addedPredicate, removedPredicate);
      } else if (addedPredicate != null) {
        finalPredicate = addedPredicate;
      } else if (removedPredicate != null) {
        finalPredicate = removedPredicate;
      }
    }

    return finalPredicate;
  }

  private Predicate constructPredicate(List<String> codes, String optionsField, CriteriaBuilder cb,
      Root<Order> root) {
    if (codes.isEmpty()) {
      return null;
    }

    var predicates = new ArrayList<Predicate>();
    for (String code : codes) {
      predicates.add(cb.isTrue(cb.function(
          "jsonb_array_element_exists",
          Boolean.class,
          root.get(optionsField),
          cb.literal("code"),
          cb.literal(code)
      )));
    }

    return cb.and(predicates.toArray(new Predicate[0]));
  }

  @Override
  public List<Order> findByCreatedDateRange(long brandId, LocalDate dateFrom, LocalDate dateTo) {
    ZoneId zone = ZoneId.of(OmConstants.BERLIN_TIMEZONE);
    ZonedDateTime dateRangeFrom = dateFrom.atStartOfDay(zone);
    ZonedDateTime dateRangeTo = dateTo.atTime(LocalTime.MAX)
                                      .atZone(zone);
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(Order.class);
    var root = cq.from(Order.class);
    var predicates = cb.and(cb.equal(root.get("brand")
                                         .get("id"), brandId),
        cb.between(root.get("createdDate"), dateRangeFrom, dateRangeTo));
    return em.createQuery(cq.select(root)
                            .where(predicates)
                            .orderBy(cb.asc(root.get("createdDate"))))
             .getResultList();
  }

  @Override
  public List<SalesOrderKpiMonthlyContentHolder> getSalesOrderMonthlyReport() {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(SalesOrderKpiMonthlyContentHolder.class);
    var orderRoot = query.from(Order.class);
    Join<Order, Brand> brandJoin = orderRoot.join("brand");
    Join<Brand, Organization> organizationJoin = brandJoin.join("organization");

    ZonedDateTime now = ZonedDateTime.now();
    ZonedDateTime startOfMonth = now.minusMonths(1)
                                    .withDayOfMonth(1)
                                    .truncatedTo(ChronoUnit.DAYS);
    ZonedDateTime endOfMonth = now.withDayOfMonth(1)
                                  .truncatedTo(ChronoUnit.DAYS);
    query.select(cb.construct(SalesOrderKpiMonthlyContentHolder.class,
                    organizationJoin.get("organizationLevel")
                        .alias("market"), brandJoin.get("name")
                                                   .alias("customer"),
             cb.count(orderRoot)
               .alias("count")))
         .where(cb.and(cb.greaterThanOrEqualTo(orderRoot.get("createdDate"), startOfMonth),
                 cb.lessThan(orderRoot.get("createdDate"), endOfMonth)))
         .groupBy(organizationJoin.get("organizationLevel"), brandJoin.get("name"))
         .orderBy(cb.asc(organizationJoin.get("organizationLevel")), cb.asc(brandJoin.get("name")));
    return em.createQuery(query)
             .getResultList();
  }

  @Override
  public List<String> getDistinctValuesByColumnNameAndActiveAndBrand_Id(String columnName,
      boolean active, long brandId) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery();
    var root = cq.from(Order.class);

    Join<?, ?> dynamicJoin = null;

    if (columnName.equals("description") || columnName.equals("status")) {
      dynamicJoin = root.join("status", JoinType.INNER);
    }else if (columnName.equals("orderConfirmationStatus")) {
        dynamicJoin = root.join("orderConfirmationStatus", JoinType.LEFT);
    }
    var isExternal = applicationContextUtil.isExternalApp();
    String mappedColumnName = PageableRequestUtil.mapColumnName(columnName, isExternal);
    Expression<String> columnExpression;

    if (dynamicJoin != null) {
      columnExpression = dynamicJoin.get(mappedColumnName);
    } else {
      columnExpression = root.get(mappedColumnName);
    }
//    var predicates = cb.and(cb.equal(root.get("brand")
//                                         .get("id"), brandId),
//        cb.equal(root.get("active"), active));
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    if (isExternal) {
      predicates.add(cb.equal(root.get("visible"), true));
    }
    return em.createQuery(cq.select(columnExpression)
                            .where(predicates.toArray(new Predicate[0]))
                            .orderBy(cb.asc(columnExpression)))
             .getResultList()
             .stream()
             .filter(Objects::nonNull)
             .map(result -> {
               if (result instanceof Color c) {
                 return c;
               } else {
                 return result;
               }
             })
             .map(Object::toString)
             .distinct()
             .toList();
  }
  
  @Override
  public List<OrderExportDto> findAllByActiveAndBrandId(long brandId, boolean isExternal, int offset, int batchSize) {
  	var criteriaBuilder = em.getCriteriaBuilder();
      CriteriaQuery<OrderExportDto> criteriaQuery = criteriaBuilder.createQuery(OrderExportDto.class);
      Root<Order> orderRoot = criteriaQuery.from(Order.class);
      Join<Order, OrderStatus> orderStatusJoin = orderRoot.join("status", JoinType.INNER);
      Join<Order, DeliveryLocation> deliveryJoin = orderRoot.join("deliveryLocation", JoinType.LEFT);
      Root<Country> targetCountry = criteriaQuery.from(Country.class);
      Root<Country> pricingCountry = criteriaQuery.from(Country.class);
     
      var predicates = new ArrayList<>();    
      predicates.add(criteriaBuilder.equal(orderRoot.get("active"), OmConstants.ACTIVE));
      predicates.add(criteriaBuilder.equal(orderRoot.get("brand").get("id"), brandId)); 
      predicates.add(criteriaBuilder.equal(orderRoot.get("consumingMarket"), targetCountry.get("countryCode")));
      predicates.add(criteriaBuilder.equal(orderRoot.get("orderingMarket"), pricingCountry.get("countryCode")));

  	if (isExternal) {
  		predicates.add(criteriaBuilder.equal(orderRoot.get("visible"), OmConstants.VISIBLE));
  	}
      criteriaQuery.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));
      criteriaQuery.select(criteriaBuilder.construct(OrderExportDto.class,
              orderRoot.get("id"),
              orderRoot.get("createdDate"),
              orderRoot.get("dealNumber"),
              orderRoot.get("externalOrderId"),
              orderRoot.get("number"),
              orderRoot.get("baumuster"),
              orderRoot.get("nst"),
              orderRoot.get("portfolioId"),
              orderRoot.get("customerModelName"),
              orderRoot.get("templateName"),
              orderRoot.get("changeabilityDate"),
              orderRoot.get("cancellationDate"),
              orderRoot.get("calculatedProductionDateTo"),
              orderRoot.get("requestedDeliveryDateFrom"),
              orderRoot.get("requestedDeliveryDateTo"),
              orderRoot.get("invoiceDate"),
              orderRoot.get("invoiceNo"),
              orderRoot.get("lastModifiedDate"),
              orderRoot.get("vehicleConfiguration"),                        
              orderStatusJoin.get("color"),
              orderStatusJoin.get("description"),
              orderStatusJoin.get("externalColor"),
              orderStatusJoin.get("externalDescription"),
              orderRoot.get("initConfig"),
              orderRoot.get("addedOptions"),
              orderRoot.get("removedOptions"),
              orderRoot.get("deltaWeight"),
              orderRoot.get("consumingMarket"),
              targetCountry.get("countryName").alias("targetCountry"),
              orderRoot.get("orderingMarket"),
              pricingCountry.get("countryName").alias("pricingCountry"),
              orderRoot.get("discountBaseVehicle"),
              orderRoot.get("discountEquipment"),
              orderRoot.get("baseVehiclePrice"),
              orderRoot.get("additionalOptionsPrice"),            
              orderRoot.get("bodybuilderWorkCost"),
              orderRoot.get("totalVehiclePrice"),
              orderRoot.get("netVehiclePrice"),
              orderRoot.get("netOrderValue"),
              orderRoot.get("transportationCost"),
              orderRoot.get("tosKey"),
              deliveryJoin.get("name"),
              orderRoot.get("vin"),
              orderRoot.get("plannedDeliveryDate"),
              orderRoot.get("plannedDeliveryDateInclLeadtime"),
              orderRoot.get("deliveryDateQuota"),
              orderRoot.get("plantId"),
              orderRoot.get("plantName"),
              orderRoot.get("productionNumber"),
              orderRoot.get("vehicleProductionStartDate"),
              orderRoot.get("vehicleProductionEndDate"),
              orderRoot.get("vehicleDispatchDate"),
              orderRoot.get("pdi"),
              orderRoot.get("bankStatusFinal"),
              orderRoot.get("registrationCertificateNumber"),
              orderRoot.get("registrationCertificateDispatchDate"),
              orderRoot.get("isLeasing"),
              orderRoot.get("errorReason"),
              orderRoot.get("comment"),
              orderRoot.get("internalComment"),
              orderRoot.get("ibisNumber"),
              orderRoot.get("request")                       
      ));
      TypedQuery<OrderExportDto> query = em.createQuery(criteriaQuery);
      query.setFirstResult(offset);
      query.setMaxResults(batchSize);
      return query.getResultList();
  }

  @Override
  public List<OrderExportDto> findAllByActiveAndBrandIdAndIdsIn(List<Long> ids, long brandId) {
  	var criteriaBuilder = em.getCriteriaBuilder();
      CriteriaQuery<OrderExportDto> criteriaQuery = criteriaBuilder.createQuery(OrderExportDto.class);
      Root<Order> orderRoot = criteriaQuery.from(Order.class);
      Join<Order, OrderStatus> orderStatusJoin = orderRoot.join("status", JoinType.INNER);
      Join<Order, DeliveryLocation> deliveryJoin = orderRoot.join("deliveryLocation", JoinType.LEFT);
      Root<Country> targetCountry = criteriaQuery.from(Country.class);
      Root<Country> pricingCountry = criteriaQuery.from(Country.class);
     
      var predicates = new ArrayList<>();    
      predicates.add(criteriaBuilder.equal(orderRoot.get("active"), OmConstants.ACTIVE));
      predicates.add(criteriaBuilder.equal(orderRoot.get("brand").get("id"), brandId)); 
      predicates.add(orderRoot.get("id").in(ids)); 
      predicates.add(criteriaBuilder.equal(orderRoot.get("consumingMarket"), targetCountry.get("countryCode")));
      predicates.add(criteriaBuilder.equal(orderRoot.get("orderingMarket"), pricingCountry.get("countryCode")));
      
      criteriaQuery.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));
      criteriaQuery.select(criteriaBuilder.construct(OrderExportDto.class,
              orderRoot.get("id"),
              orderRoot.get("createdDate"),
              orderRoot.get("dealNumber"),
              orderRoot.get("externalOrderId"),
              orderRoot.get("number"),
              orderRoot.get("baumuster"),
              orderRoot.get("nst"),
              orderRoot.get("portfolioId"),
              orderRoot.get("customerModelName"),
              orderRoot.get("templateName"),
              orderRoot.get("changeabilityDate"),
              orderRoot.get("cancellationDate"),
              orderRoot.get("calculatedProductionDateTo"),
              orderRoot.get("requestedDeliveryDateFrom"),
              orderRoot.get("requestedDeliveryDateTo"),
              orderRoot.get("invoiceDate"),
              orderRoot.get("invoiceNo"),
              orderRoot.get("lastModifiedDate"),
              orderRoot.get("vehicleConfiguration"),                        
              orderStatusJoin.get("color"),
              orderStatusJoin.get("description"),
              orderStatusJoin.get("externalColor"),
              orderStatusJoin.get("externalDescription"),
              orderRoot.get("initConfig"),
              orderRoot.get("addedOptions"),
              orderRoot.get("removedOptions"),
              orderRoot.get("deltaWeight"),
              orderRoot.get("consumingMarket"),
              targetCountry.get("countryName").alias("targetCountry"),
              orderRoot.get("orderingMarket"),
              pricingCountry.get("countryName").alias("pricingCountry"),
              orderRoot.get("discountBaseVehicle"),
              orderRoot.get("discountEquipment"),
              orderRoot.get("baseVehiclePrice"),
              orderRoot.get("additionalOptionsPrice"),            
              orderRoot.get("bodybuilderWorkCost"),
              orderRoot.get("totalVehiclePrice"),
              orderRoot.get("netVehiclePrice"),
              orderRoot.get("netOrderValue"),
              orderRoot.get("transportationCost"),
              orderRoot.get("tosKey"),
              deliveryJoin.get("name"),
              orderRoot.get("vin"),
              orderRoot.get("plannedDeliveryDate"),
              orderRoot.get("plannedDeliveryDateInclLeadtime"),
              orderRoot.get("deliveryDateQuota"),
              orderRoot.get("plantId"),
              orderRoot.get("plantName"),
              orderRoot.get("productionNumber"),
              orderRoot.get("vehicleProductionStartDate"),
              orderRoot.get("vehicleProductionEndDate"),
              orderRoot.get("vehicleDispatchDate"),
              orderRoot.get("pdi"),
              orderRoot.get("bankStatusFinal"),
              orderRoot.get("registrationCertificateNumber"),
              orderRoot.get("registrationCertificateDispatchDate"),
              orderRoot.get("isLeasing"),
              orderRoot.get("errorReason"),
              orderRoot.get("comment"),
              orderRoot.get("internalComment"),
              orderRoot.get("ibisNumber"),
              orderRoot.get("request")                       
      ));
      TypedQuery<OrderExportDto> query = em.createQuery(criteriaQuery);
      return query.getResultList();
  }
}
