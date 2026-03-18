package com.mercedesbenz.om.common.repository.criteria.impl;

import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;

import com.mercedesbenz.om.common.dto.MasterDataFilter;
import com.mercedesbenz.om.common.dto.page.FilterDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.criteria.MasterDataCriteriaRepository;
import com.mercedesbenz.om.common.repository.projection.MasterDataFilterOptionProjection;
import com.mercedesbenz.om.common.repository.projection.YearProjection;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.mercedesbenz.om.common.dto.MasterDataFilter;
import com.mercedesbenz.om.common.dto.page.FilterDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.OrderAmendmentSettings;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.repository.criteria.MasterDataCriteriaRepository;
import com.mercedesbenz.om.common.repository.projection.MasterDataFilterOptionProjection;
import com.mercedesbenz.om.common.repository.projection.YearProjection;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Order;

public record MasterDataCriteriaRepositoryImpl(EntityManager em,
                                               ApplicationContextUtil applicationContextUtil) implements
    MasterDataCriteriaRepository {

  private static final String YEAR = "YEAR";
  private static final String VALIDITY_PERIOD = "validityPeriod";
  private static final String GREY = "GREY";
  private static final String GREEN = "GREEN";
  private static final String RED = "RED";


  @Override
  public List<MasterData> findAllByIdOrParentId(List<Long> ids) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);

    var root = cq.from(MasterData.class);

    var predicates = new ArrayList<Predicate>();
    predicates.add(root.get("id")
                       .in(ids));
    predicates.add(root.get("parentMasterData")
                       .get("id")
                       .in(ids));

    return em.createQuery(
                 cq.select(root)
                   .where(cb.or(predicates.toArray(new Predicate[0]))))
             .getResultList();
  }

  @Override
  public List<MasterData> findAllByBrandIdAndTypeAndActive(long brandId, MasterDataType type,
      boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);

    var root = cq.from(MasterData.class);

    return em.createQuery(
                 cq.select(root)
                   .where(predicates(brandId, type, active, cb, root)
                       .toArray(new Predicate[0])))
             .getResultList();
  }

  @Override
  public Page<MasterData> findAllByBrandIdAndTypeAndActiveAndQuery(long brandId,
      MasterDataType type,
      boolean active, PageableRequest pageableRequest) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);
    var root = cq.from(MasterData.class);

    var requestedSort = pageableRequest.getSorting();
    boolean isRemainingVolumeSort = Optional.ofNullable(requestedSort)
            .map(SortDto::getField)
            .filter(field -> "remainingVolume".equals(field))
            .isPresent();
    var sort = Optional.ofNullable(requestedSort)
                       .filter(rs -> isNotBlank(rs.getField()))
                       .filter(rs -> !"remainingVolume".equals(rs.getField()))
                       .map(rs -> {
                         var field = rs.getField()
                                       .equals("vehicleNetPrice") ?
                             "configuration.contractPrice" : rs.getField();
                         return rs.isOrder() ?
                             Sort.by(field).ascending().and(Sort.by("id").ascending()) :
                             Sort.by(field).descending().and(Sort.by("id").ascending());
                       })
                       .orElse(Sort.by("baumuster").ascending()
                                   .and(Sort.by("typeRestrictions").ascending())
                                   .and(Sort.by("id").ascending()));

    var search = pageableRequest.getSearchValue();
    var filters = pageableRequest.getFiltering();
    var predicates = predicates(brandId, type, search, active, cb, root);

    predicates.addAll(filterPredicates(filters, cb, root));

    var pageable = pageableRequest.getPageable();
    var pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
    var sortOrders = isRemainingVolumeSort
  	      ? getRemainingVolumeSortOrders(cb, root, requestedSort.isOrder())
  	      : QueryUtils.toOrders(sort, root, cb);

    var result = em.createQuery(
                       cq.select(root)
                         .where(predicates.toArray(new Predicate[0]))
                         //  .orderBy(QueryUtils.toOrders(sort, root, cb)))
                         .orderBy(sortOrders))
                   .setFirstResult((int) pageRequest.getOffset())
                   .setMaxResults(pageRequest.getPageSize())
                   .getResultList();

    var countQuery = cb.createQuery(Long.class);
    var rootCount = countQuery.from(MasterData.class);

    var countPredicates = predicates(brandId, type, search, active, cb, rootCount);
    countPredicates.addAll(filterPredicates(filters, cb, rootCount));

    var count = em.createQuery(countQuery.select(
                                             cb.countDistinct(rootCount.get("id")))
                                         .where(countPredicates.toArray(new Predicate[0])))
                  .getSingleResult();

    return new PageImpl<>(result, pageRequest, count);
  }

  private List<jakarta.persistence.criteria.Order> getRemainingVolumeSortOrders(
		    CriteriaBuilder cb, Root<MasterData> root, boolean ascending) {
		  var plannedVolume = cb.coalesce(root.get("plannedVolume"), 0L);
		  var consumedVolume = cb.coalesce(root.get("consumedVolume"), 0L);
		  var remaining = cb.diff(plannedVolume, consumedVolume);

		  return ascending
		      ? List.of(cb.asc(remaining), cb.asc(root.get("id")))
		      : List.of(cb.desc(remaining), cb.asc(root.get("id")));
		}

  @Override
  public List<MasterData> findAllBuildableActiveMasterData(long brandId, MasterDataType type,
      boolean active, boolean isValid) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);
    var root = cq.from(MasterData.class);
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));
    predicates.add(cb.equal(root.get("isValid"), isValid));
    return em.createQuery(cq.select(root)
                            .where(cb.and(predicates.toArray(new Predicate[0]))))
             .getResultList();
  }

  @Override
  public Set<YearProjection> findYears(long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(YearProjection.class);

    var root = cq.from(MasterData.class);

    return new HashSet<>(em.createQuery(
                               cq.multiselect(cb.function("date_part",
                                         Integer.class,
                                         cb.literal(YEAR),
                                         root.get("validFrom")),
                                     cb.function("date_part",
                                         Integer.class,
                                         cb.literal(YEAR),
                                         root.get("validTo")))
                                 .where(cb.and(
                                     cb.equal(root.get("brand")
                                                  .get("id"), brandId),
                                     cb.equal(root.get("active"), active))))
                           .getResultList());
  }

  @Override
  public List<MasterData> findAllByBranIdAndTypeAndActiveAndValidFromAndValidTo(long brandId,
      MasterDataType type, boolean active, LocalDate validFrom, LocalDate validTo) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);

    var root = cq.from(MasterData.class);

    return em.createQuery(
                 cq.select(root)
                   .where(deliveryPlanPredicates(brandId, type, active, validFrom, validTo, cb, root)
                       .toArray(new Predicate[0])))
             .getResultList();
  }

  @Override
  public Page<MasterData> findAllByActiveAndBrandCustomerNumber(boolean active,
      String customerNumber, Pageable pageable) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);

    var root = cq.from(MasterData.class);

    var result = em.createQuery(
                       cq.select(root)
                         .where(apiPredicates(active, customerNumber, cb, root)
                             .toArray(new Predicate[0]))
                         .orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb)))
                   .setFirstResult((int) pageable.getOffset())
                   .setMaxResults(pageable.getPageSize())
                   .getResultList();

    var countQuery = cb.createQuery(Long.class);
    var rootCount = countQuery.from(MasterData.class);

    var count = 0L;
    if (!result.isEmpty()) {
      count = em.createQuery(countQuery.select(
                                           cb.countDistinct(rootCount.get("id")))
                                       .where(apiPredicates(active, customerNumber, cb, rootCount)
                                           .toArray(new Predicate[0])))
                .getSingleResult();
    }

    return new PageImpl<>(result, pageable, count);
  }

  private String getSortProperty(String name, MasterDataType type) {
    if (isNotBlank(name)) {
      return name;
    }

    if (MasterDataType.SALES_TYPES == type) {
      return "baumuster";
    }

    return "name";
  }

  @Override
  public List<MasterDataFilterOptionProjection> findAllDistinctBySalesTypeAndBrandIdAndQuery(
      MasterDataType type, long brandId, String query, boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterDataFilterOptionProjection.class);

    var root = cq.from(MasterData.class);

    return em.createQuery(
                 cq.select(cb.construct(MasterDataFilterOptionProjection.class,
                       root.get("id"),
                       root.get("name"),
                       root.get("baumuster"),
                       root.get("nst"),
                       root.get("customerModelName"),
                       root.get("salesReferenceName"),
                       root.get("configuration")
                           .get("basePrice"),
                       root.get("configurationDate"),
                       root.get("lastModifiedDate"),
                       root.get("validFrom"),
                       root.get("validTo")))
                   .distinct(true)
                   .where(externalPredicates(type, brandId, query, MasterDataFilter.builder()
                                                                                   .build(), active, cb,
                       root)
                       .toArray(new Predicate[0])))
             .getResultList();
  }

  @Override
  public List<MasterData> findAllByConstraintsRequestAndActive(String baumuster, String nst,
                                                                long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(MasterData.class);
    var root = query.from(MasterData.class);
    var predicates = cb.and(
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("active"), active),
        cb.equal(root.get("baumuster"), baumuster),
        cb.equal(root.get("nst"), nst)
    );
    return em.createQuery(query.select(root)
                               .where(predicates))
             .getResultList();
  }

  @Override
  public Long getNextSequenceValue(String sequenceName) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(Long.class);
    return em.createQuery(
                 query.select(cb.function("nextval", Long.class, cb.literal(sequenceName))))
             .getSingleResult();
  }

  @Override
  public Set<String> findTemplateNamesByBrandIdAndActive(long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(String.class);

    var root = cq.from(MasterData.class);

    return new HashSet<>(em.createQuery(
                               cq.select(root.get("name"))
                                 .distinct(true)
                                 .where(cb.and(
                                     cb.equal(root.get("brand")
                                                  .get("id"), brandId),
                                     cb.equal(root.get("active"), active))))
                           .getResultList());
  }

  @Override
  public Set<String> findPortfolioModelNamesByBrandIdAndActiveAndType(long brandId, boolean active,
      int type) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(String.class);

    var root = cq.from(MasterData.class);

    return new HashSet<>(em.createQuery(
                               cq.select(root.get("customerModelName"))
                                 .distinct(true)
                                 .where(cb.and(
                                     cb.equal(root.get("brand")
                                                  .get("id"), brandId),
                                     cb.equal(root.get("active"), active),
                                     cb.equal(root.get("type"), type))))
                           .getResultList());
  }

  @Override
  public List<MasterData> findAllByCustomerModelName(String customerModelName, long brandId) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(MasterData.class);
    var root = query.from(MasterData.class);
    var predicates = cb.and(
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("customerModelName"), customerModelName),
        cb.isTrue(root.get("active"))
    );
    return em.createQuery(query.select(root)
                               .where(predicates))
             .getResultList();
  }

  private List<Predicate> externalPredicates(MasterDataType type, long brandId, String query,
      MasterDataFilter filter, boolean active, CriteriaBuilder cb, Root<MasterData> root) {
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));

    filterPredicates(type, filter, cb, root, predicates);
    searchExternalPredicates(type, query, cb, root, predicates);

    return predicates;
  }

  private List<Predicate> predicates(long brandId, MasterDataType type, boolean active,
      CriteriaBuilder cb, Root<MasterData> root) {
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));

    return predicates;
  }

  private List<Predicate> predicates(long brandId, MasterDataType type, String query,
      boolean active,
      CriteriaBuilder cb, Root<MasterData> root) {
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));

    searchPredicates(query, type, cb, root, predicates);

    return predicates;
  }

  private List<Predicate> apiPredicates(boolean active, String customerNumber, CriteriaBuilder cb,
      Root<MasterData> root) {
    return List.of(
        cb.equal(root.get("brand")
                     .get("customerNumber"), customerNumber),
        cb.equal(root.get("active"), active));
  }

  private void searchExternalPredicates(MasterDataType type, String query, CriteriaBuilder cb,
      Root<MasterData> root, List<Predicate> predicates) {
    if (isNotBlank(query)) {
      var formatted = query.trim()
                           .toLowerCase();
      List<Predicate> orPredicates = new ArrayList<>();

      orPredicates.add(cb.like(
          cb.lower(root.get("baumuster")
                       .as(String.class)), "%" + formatted + "%"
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
          cb.lower(root.get("configuration")
                       .get("basePrice")
                       .as(String.class)), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("configurationDate"),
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
                  "to_char", String.class, root.get("validFrom"),
                  cb.literal("dd.MM.yyyy")), " - "),
              cb.function(
                  "to_char", String.class, root.get("validTo"),
                  cb.literal("dd.MM.yyyy"))), "%" + formatted + "%"
      ));

      if (MasterDataType.TEMPLATES == type) {
        orPredicates.add(cb.like(
            cb.lower(root.get("id")
                         .as(String.class)), "%" + formatted + "%"
        ));
        orPredicates.add(cb.like(
            cb.lower(root.get("name")), "%" + formatted + "%"
        ));

        if (OmConstants.BUILDABLE.toLowerCase()
                                 .contains(formatted)) {
          orPredicates.add(cb.equal(root.get("isValid"), OmConstants.BUILDABLE.toLowerCase()
                                                                              .contains(
                                                                                  formatted)));
        } else if (OmConstants.NOT_BUILDABLE.toLowerCase()
                                            .contains(formatted)) {
          orPredicates.add(cb.or(
              cb.equal(root.get("isValid"), OmConstants.NOT_BUILDABLE.toLowerCase()
                                                                     .contains(formatted)),
              cb.isNull(root.get("isValid"))));
        }
      }

      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
    }
  }

  private void searchPredicates(String query, MasterDataType type, CriteriaBuilder cb,
      Root<MasterData> root, List<Predicate> predicates) {
    if (isNotBlank(query)) {
      var formatted = query.trim()
                           .toLowerCase();
      List<Predicate> orPredicates = new ArrayList<>();
      var externalApp = applicationContextUtil.isExternalApp();

      orPredicates.add(cb.like(
          cb.lower(cb.toString(root.get("portfolioId"))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
            cb.lower(root.get("range")), "%" + formatted + "%"
      ));
      if (externalApp && type == MasterDataType.TEMPLATES) {
        orPredicates.add(cb.like(
            cb.lower(root.get("name")), "%" + formatted + "%"
        ));
      }
      orPredicates.add(cb.like(
          cb.lower(root.get("dealNumber")), "%" + formatted + "%"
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
          cb.lower(cb.toString(root.get("typeRestrictions"))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.concat(cb.concat(cb.function(
                  "to_char", String.class, root.get("validFrom"),
                  cb.literal("dd.MM.yyyy")), " - "),
              cb.function(
                  "to_char", String.class, root.get("validTo"),
                  cb.literal("dd.MM.yyyy"))), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.function(
              "to_char", String.class, root.get("lastModifiedDate"),
              cb.literal("dd.MM.yyyy HH24:MI")), "%" + formatted + "%"
      ));
      orPredicates.add(cb.like(
          cb.lower(cb.toString(root.get("configuration")
                       .get("contractPrice"))), "%" + formatted + "%"
      ));
      var plannedVolume = cb.coalesce(root.get("plannedVolume"), 0L);
      var consumedVolume = cb.coalesce(root.get("consumedVolume"), 0L);
      var remaining = cb.diff(plannedVolume, consumedVolume);
      Expression<Character> charExpr = remaining.as(Character.class);
      orPredicates.add(cb.like(
          cb.lower(cb.toString(charExpr)), "%" + formatted + "%"
      ));
      if (!externalApp) {
        if (GREY.toLowerCase()
                .contains(formatted)) {
          orPredicates.add(cb.isNull(root.get("isValid")));
        }
        if (GREEN.toLowerCase()
                 .contains(formatted)) {
          orPredicates.add(cb.isTrue(root.get("isValid")));
        }
        if (RED.toLowerCase()
               .contains(formatted)) {
          orPredicates.add(cb.isFalse(root.get("isValid")));
        }
      }

      predicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
    }
  }

  private List<Predicate> filterPredicates(List<FilterDto> filters, CriteriaBuilder cb,
      Root<MasterData> root) {
    var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    var predicates = new ArrayList<Predicate>();
    var dateColumns = List.of("validFrom", "lastModifiedDate");
    var typeRestrictions = "typeRestrictions";
    var vehicleNetPrice = "vehicleNetPrice";
    var testStatus = "isValid";
    var remainingVolume = "remainingVolume";

    filters.forEach(filter -> {
      if (CollectionUtils.isNotEmpty(filter.getValues())) {
        var orConditions = filter.getValues()
                                 .stream()
                                 .map(value -> {
                                   if (dateColumns.contains(filter.getColumn())) {
                                     var fromDate = LocalDate.parse(value.substring(0, 10),
                                         formatter);
                                     var toDate = LocalDate.parse(value.substring(13, 23),
                                         formatter);
                                     return cb.between(root.get(filter.getColumn()), fromDate,
                                         toDate);
                                   } else if (vehicleNetPrice.equals(filter.getColumn())) {
                                     return cb.equal(cb.round(root.get("configuration").get("contractPrice")
                                                                  .as(BigDecimal.class), 2)
                                                       .as(String.class), value);
                                   } else if (remainingVolume.equals(filter.getColumn())) {
                                       var plannedVolume = cb.coalesce(root.get("plannedVolume"), 0L);
                                       var consumedVolume = cb.coalesce(root.get("consumedVolume"), 0L);
                                       var remaining = cb.diff(plannedVolume, consumedVolume);
                                       return cb.equal(remaining.as(String.class), value);
                                   } else if (testStatus.equals(filter.getColumn())) {
                                     if (GREY.equals(value)) {
                                       return cb.isNull(root.get("isValid"));
                                     } else if (GREEN.equals(value)) {
                                       return cb.isTrue(root.get("isValid"));
                                     } else {
                                       return cb.isFalse(root.get("isValid"));
                                     }
                                   } else if (typeRestrictions.equals(filter.getColumn())) {
                                     var typeRestrictionsStr =
                                         cb.lower(root.get("typeRestrictions")
                                                      .as(String.class));
                                     if (value.contains(PLUS)) {
                                       var values = value.split("\\+");
                                       var subPredicates = new ArrayList<Predicate>();
                                       for (var val : values) {
                                         subPredicates.add(cb.like(
                                             typeRestrictionsStr,
                                             "%" + val.trim()
                                                      .toLowerCase() + "%"
                                         ));
                                       }
                                       return cb.and(subPredicates.toArray(new Predicate[0]));
                                     } else {
                                       return cb.like(typeRestrictionsStr,
                                           "%" + value.toLowerCase() + "%");
                                     }
                                   } else {
                                     return cb.equal(cb.toString(root.get(filter.getColumn()).as(Character.class)), value);
                                   }
                                 })
                                 .toList();

        predicates.add(cb.or(orConditions.toArray(new Predicate[0])));
      }
    });
    return predicates;
  }

  private void filterPredicates(MasterDataType type, MasterDataFilter filter, CriteriaBuilder cb,
      Root<MasterData> root, ArrayList<Predicate> predicates) {
    if (Objects.nonNull(filter)) {
      var templateId = Optional.ofNullable(filter.getTemplateId())
                               .orElse(Collections.emptySet());
      var templateName = Optional.ofNullable(filter.getTemplateName())
                                 .orElse(Collections.emptySet());
      var baumuster = Optional.ofNullable(filter.getBaumuster())
                              .orElse(Collections.emptySet());
      var nst = Optional.ofNullable(filter.getNst())
                        .orElse(Collections.emptySet());
      var customerModelName = Optional.ofNullable(filter.getCustomerModelName())
                                      .orElse(Collections.emptySet());
      var salesReferenceName = Optional.ofNullable(filter.getSalesReferenceName())
                                       .orElse(Collections.emptySet());
      var basePrice = Optional.ofNullable(filter.getBasePrice())
                              .orElse(Collections.emptySet());
      List<Predicate> orPredicates = new ArrayList<>();

      if (CollectionUtils.isNotEmpty(baumuster)) {
        orPredicates.add(root.get("baumuster")
                             .in(baumuster));
      }
      if (CollectionUtils.isNotEmpty(nst)) {
        orPredicates.add(root.get("nst")
                             .in(nst));
      }
      if (CollectionUtils.isNotEmpty(customerModelName)) {
        orPredicates.add(root.get("customerModelName")
                             .in(customerModelName));
      }
      if (CollectionUtils.isNotEmpty(salesReferenceName)) {
        orPredicates.add(root.get("salesReferenceName")
                             .in(salesReferenceName));
      }

            /*if (Objects.nonNull(filter.getBasePrice())) {
                orPredicates.add(cb.between(root.get("configuration").get("basePrice"),
                        filter.getBasePrice().getMin(), filter.getBasePrice().getMax()));
            }*/
      if (CollectionUtils.isNotEmpty(basePrice)) {
        orPredicates.add(root.get("configuration")
                             .get("basePrice")
                             .in(basePrice));
      }

      if (Objects.nonNull(filter.getLastModifiedDate())) {
        orPredicates.add(cb.between(root.get("lastModifiedDate"),
            filter.getLastModifiedDate()
                  .getMin(), filter.getLastModifiedDate()
                                   .getMax()));
      }
      if (Objects.nonNull(filter.getConfigurationDate())) {
        orPredicates.add(cb.between(root.get("configurationDate"),
            filter.getConfigurationDate()
                  .getMin(), filter.getConfigurationDate()
                                   .getMax()));
      }

      if (Objects.nonNull(filter.getValidityPeriod())) {
        orPredicates.add(cb.and(
            cb.greaterThanOrEqualTo(root.get("validFrom"), filter.getValidityPeriod()
                                                                 .getMin()),
            cb.lessThanOrEqualTo(root.get("validTo"), filter.getValidityPeriod()
                                                            .getMax())
        ));
      }

      if (MasterDataType.TEMPLATES == type) {
        if (CollectionUtils.isNotEmpty(templateId)) {
          orPredicates.add(root.get("id")
                               .in(templateId));
        }

        if (CollectionUtils.isNotEmpty(templateName)) {
          orPredicates.add(root.get("name")
                               .in(templateName));
        }

        if (Objects.nonNull(filter.getValid())) {
          orPredicates.add(cb.equal(root.get("isValid"), filter.getValid()));
        }
      }

      predicates.add(cb.and(orPredicates.toArray(new Predicate[0])));

    }
  }

  private List<Predicate> deliveryPlanPredicates(long brandId, MasterDataType type, boolean active,
      LocalDate dateFrom, LocalDate dateTo,
      CriteriaBuilder cb, Root<MasterData> root) {
    var predicates = new ArrayList<Predicate>();

    predicates.add(cb.equal(root.get("brand")
                                .get("id"), brandId));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.or(
        cb.between(root.get("validFrom"), dateFrom, dateTo),
        cb.between(root.get("validTo"), dateFrom, dateTo)
    ));

    return predicates;
  }

  @Override
  public long getCountByCustomerModelNameAndValidityRangeAndBrandIdAndActive(
      String customerModelName,
      LocalDate validFrom, LocalDate validTo, long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(MasterData.class);
    var root = query.from(MasterData.class);
    var predicates = cb.and(
        cb.equal(root.get("customerModelName"), customerModelName),
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("active"), active),
        cb.or(cb.between(root.get("validFrom"), validFrom, validTo),
            cb.between(root.get("validTo"), validFrom, validTo),
            cb.and(cb.lessThanOrEqualTo(root.get("validFrom"), validFrom),
                cb.greaterThanOrEqualTo(root.get("validTo"), validTo))));
    return em.createQuery(query.select(root)
                               .where(predicates))
             .getResultList()
             .size();
  }

  @Override
  public long getCountByCustomerModelNameAndValidFromAndValidToAndBrandIdAndActive(
      String customerModelName,
      LocalDate validFrom, LocalDate validTo, long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(MasterData.class);
    var root = query.from(MasterData.class);
    var predicates = cb.and(
        cb.equal(root.get("customerModelName"), customerModelName),
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("active"), active),
        cb.equal(root.get("validFrom"), validFrom),
        cb.equal(root.get("validTo"), validTo));
    return em.createQuery(query.select(root)
                               .where(predicates))
             .getResultList()
             .size();
  }

  @Override
  public Optional<MasterData> findByPortfolioIdAndDate(Long portfolioId, LocalDate date,
      long brandId, boolean active) {
    var cb = em.getCriteriaBuilder();
    var query = cb.createQuery(MasterData.class);
    var root = query.from(MasterData.class);
    var predicates = cb.and(
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("portfolioId"), portfolioId),
        cb.equal(root.get("active"), active),
        cb.lessThanOrEqualTo(root.get("validFrom"), date),
        cb.greaterThanOrEqualTo(root.get("validTo"), date)
    );
    return em.createQuery(query.select(root)
                               .where(predicates))
             .getResultList()
             .stream()
             .findFirst();
  }

  @Override
  public List<String> getDistinctValuesByColumnNameAndMasterDateTypeAndActiveAndBrand_Id(
      String columnName, MasterDataType type,
      boolean active, long brandId) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery();
    var root = cq.from(MasterData.class);

    var predicates = cb.and(cb.equal(root.get("brand")
                                         .get("id"), brandId),
        cb.equal(root.get("active"), active),
        cb.equal(root.get("type"), type.getTypeId())
    );

    if (columnName.equals("typeRestrictions")) {
      Expression<String> columnExpression = root.get(columnName);

      var fetchedList = em.createQuery(cq.select(columnExpression)
                                         .where(predicates)
                                         .orderBy(cb.asc(columnExpression)))
                          .getResultList()
                          .stream()
                          .filter(Objects::nonNull)
                          .map(Object::toString)
                          .distinct()
                          .toList();

      Set<String> distinctValues = new HashSet<>();

      fetchedList.stream()
                 .map(this::getTypeRestrictions)
                 .filter(CollectionUtils::isNotEmpty)
                 .forEach(restrictions -> {
                   distinctValues.add(String.join(PLUS, restrictions));
                   distinctValues.addAll(restrictions);
                 });

      return new ArrayList<>(distinctValues);
    }
    if ("remainingVolume".equals(columnName)) {
		return em.createQuery(cq.select(root).where(predicates)).getResultList().stream()
				.map(result -> (MasterData) result).map(masterData -> {
					Long plannedVolume = Optional.ofNullable(masterData.getPlannedVolume()).orElse(0L);
					Long consumedVolume = masterData.getConsumedVolume();
					return plannedVolume - consumedVolume;})
				.distinct()
				.map(String::valueOf)
				.toList();
	}

    Expression<String> columnExpression;
    var vehicleNetPrice = "vehicleNetPrice";
    if (vehicleNetPrice.equals(columnName)) {
      columnExpression = root.get("configuration")
                             .get("contractPrice");
    } else {
      columnExpression = root.get(columnName);
    }
    return em.createQuery(cq.select(columnExpression)
                            .where(predicates)
                            .orderBy(cb.asc(columnExpression)))
             .getResultList()
             .stream()
             .map(result -> {
               if (columnName.equals("isValid")) {
                 var valid = Boolean.TRUE.equals(result) ? GREEN : RED;
                 return Objects.isNull(result) ? GREY : valid;
               } else if (result instanceof Double price) {
                 return String.format("%.2f", price);
               } else {
                 return result;
               }
             })
             .filter(Objects::nonNull)
             .map(Object::toString)
             .distinct()
             .toList();
  }

  private List<String> getTypeRestrictions(String typeRestrictionObj) {
    if (typeRestrictionObj.length() <= 2) {
      return new ArrayList<>();
    }
    typeRestrictionObj = typeRestrictionObj.substring(1, typeRestrictionObj.length() - 1);
    return Arrays.stream(typeRestrictionObj.split(", "))
                 .toList();
  }

  @Override
  public List<MasterData> findAllByIdInAndBrandIdAndTypeAndActive(List<Long> ids, long brandId,
      MasterDataType type, boolean active) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);
    var root = cq.from(MasterData.class);
    var predicates = cb.and(
        root.get("id")
            .in(ids),
        cb.equal(root.get("brand")
                     .get("id"), brandId),
        cb.equal(root.get("active"), active),
        cb.equal(root.get("type"), type.getTypeId()));
    return em.createQuery(
                 cq.select(root)
                   .where(predicates))
             .getResultList();
  }

  @Override
  public Page<MasterData> getTypeChangePortfolios(MasterData portfolio, long brandId, MasterDataType type,
                                               boolean active, OrderAmendmentSettings orderAmendmentSettings,
                                                  PageableRequest pageableRequest) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery(MasterData.class);
    var root = cq.from(MasterData.class);

    var requestedSort = pageableRequest.getSorting();
    var sort = Optional.ofNullable(requestedSort)
            .filter(rs -> isNotBlank(rs.getField()))
            .map(rs -> {
              var field = rs.getField()
                      .equals("vehicleNetPrice") ?
                      "configuration.contractPrice" : rs.getField();
              return rs.isOrder() ?
                      Sort.by(field).ascending().and(Sort.by("id").ascending()) :
                      Sort.by(field).descending().and(Sort.by("id").ascending());
            })
            .orElse(Sort.by("baumuster").ascending()
                    .and(Sort.by("typeRestrictions").ascending())
                    .and(Sort.by("id").ascending()));


    var filters = pageableRequest.getFiltering();
    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand").get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.equal(root.get("hidden"), false));
    predicates.add(cb.or(cb.equal(root.get("forceHidden"), false), cb.isNull(root.get("forceHidden"))));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));
    predicates.add(cb.equal(root.get("range"), portfolio.getRange()));
    predicates.add(cb.notEqual(root.get("portfolioId"), portfolio.getPortfolioId()));
    predicates.add(cb.greaterThanOrEqualTo(root.get("validTo"), LocalDate.now()));
    predicates.add(getTypeChangePredicatesBasedOnSettings(orderAmendmentSettings, portfolio, cb, root));
    predicates.addAll(filterPredicates(filters, cb, root));

    var pageable = pageableRequest.getPageable();
    var pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

    var result = em.createQuery(
                    cq.select(root)
                            .where(predicates.toArray(new Predicate[0]))
                            .orderBy(QueryUtils.toOrders(sort, root, cb)))
            .setFirstResult((int) pageRequest.getOffset())
            .setMaxResults(pageRequest.getPageSize())
            .getResultList();

    var countQuery = cb.createQuery(Long.class);
    var rootCount = countQuery.from(MasterData.class);
    var countPredicates = new ArrayList<Predicate>();
    countPredicates.add(cb.equal(rootCount.get("brand").get("id"), brandId));
    countPredicates.add(cb.equal(rootCount.get("active"), active));
    countPredicates.add(cb.equal(rootCount.get("hidden"), false));
    countPredicates.add(cb.or(cb.equal(rootCount.get("forceHidden"), false), cb.isNull(rootCount.get("forceHidden"))));
    countPredicates.add(cb.equal(rootCount.get("type"), type.getTypeId()));
    countPredicates.add(cb.equal(rootCount.get("range"), portfolio.getRange()));
    countPredicates.add(cb.notEqual(rootCount.get("portfolioId"), portfolio.getPortfolioId()));
    countPredicates.add(cb.greaterThanOrEqualTo(rootCount.get("validTo"), LocalDate.now()));
    countPredicates.add(getTypeChangePredicatesBasedOnSettings(orderAmendmentSettings, portfolio, cb, rootCount));
    countPredicates.addAll(filterPredicates(filters, cb, rootCount));

    var count = em.createQuery(countQuery.select(cb.countDistinct(rootCount.get("id")))
                    .where(countPredicates.toArray(new Predicate[0]))).getSingleResult();

    return new PageImpl<>(result, pageRequest, count);
  }

  @Override
  public List<String> getTypeChangeFilters(MasterData portfolio,
                                        String columnName, MasterDataType type,
                                        boolean active, long brandId, OrderAmendmentSettings orderAmendmentSettings) {
    var cb = em.getCriteriaBuilder();
    var cq = cb.createQuery();
    var root = cq.from(MasterData.class);

    var predicates = new ArrayList<Predicate>();
    predicates.add(cb.equal(root.get("brand").get("id"), brandId));
    predicates.add(cb.equal(root.get("active"), active));
    predicates.add(cb.equal(root.get("hidden"), false));
    predicates.add(cb.or(cb.equal(root.get("forceHidden"), false), cb.isNull(root.get("forceHidden"))));
    predicates.add(cb.equal(root.get("type"), type.getTypeId()));
    predicates.add(cb.equal(root.get("range"), portfolio.getRange()));
    predicates.add(cb.notEqual(root.get("portfolioId"), portfolio.getPortfolioId()));
    predicates.add(cb.greaterThanOrEqualTo(root.get("validTo"), LocalDate.now()));
    predicates.add(getTypeChangePredicatesBasedOnSettings(orderAmendmentSettings, portfolio, cb, root));

    if (columnName.equals("typeRestrictions")) {
      Expression<String> columnExpression = root.get(columnName);

      var fetchedList = em.createQuery(cq.select(columnExpression)
                      .where(predicates.toArray(new Predicate[0]))
                      .orderBy(cb.asc(columnExpression)))
              .getResultList()
              .stream()
              .filter(Objects::nonNull)
              .map(Object::toString)
              .distinct()
              .toList();

      Set<String> distinctValues = new HashSet<>();

      fetchedList.stream()
              .map(this::getTypeRestrictions)
              .filter(CollectionUtils::isNotEmpty)
              .forEach(restrictions -> {
                distinctValues.add(String.join(PLUS, restrictions));
                distinctValues.addAll(restrictions);
              });
      return new ArrayList<>(distinctValues);
    }

    Expression<String> columnExpression;
    var vehicleNetPrice = "vehicleNetPrice";
    if (vehicleNetPrice.equals(columnName)) {
      columnExpression = root.get("configuration").get("contractPrice");
    } else {
      columnExpression = root.get(columnName);
    }
    return em.createQuery(cq.select(columnExpression)
                    .where(predicates.toArray(new Predicate[0]))
                    .orderBy(cb.asc(columnExpression)))
            .getResultList()
            .stream()
            .map(result -> {
              if (columnName.equals("isValid")) {
                var valid = Boolean.TRUE.equals(result) ? GREEN : RED;
                return Objects.isNull(result) ? GREY : valid;
              } else if (result instanceof Double price) {
                return String.format("%.2f", price);
              } else {
                return result;
              }
            })
            .filter(Objects::nonNull)
            .map(Object::toString)
            .distinct()
            .toList();
  }

  Predicate getTypeChangePredicatesBasedOnSettings(OrderAmendmentSettings orderAmendmentSettings, MasterData portfolio,
                                                   CriteriaBuilder cb, Root<MasterData> root){

    String baumuster = portfolio.getBaumuster();
    String nst = portfolio.getNst();

    boolean onlyNstChange = orderAmendmentSettings.getNstChange() &&
            !orderAmendmentSettings.getSteeringChange() &&
            !orderAmendmentSettings.getWheelbaseChange() &&
            !orderAmendmentSettings.getGrossVehicleWeightChange();

    List<Predicate> predicates = new ArrayList<>();

    if (onlyNstChange) {
      predicates.add(cb.equal(root.get("baumuster"), baumuster));
      return cb.and(predicates.toArray(new Predicate[0]));
    }

    StringBuilder pattern = new StringBuilder(baumuster);
    if (orderAmendmentSettings.getGrossVehicleWeightChange())
      pattern.setCharAt(4, '%'); //5th digit
    if (orderAmendmentSettings.getWheelbaseChange())
      pattern.setCharAt(5, '%'); //6th digit
    if (orderAmendmentSettings.getSteeringChange())
      pattern.setCharAt(6, '%'); //7th digit

    predicates.add(cb.like(root.get("baumuster"), pattern.toString()));

    if (Boolean.FALSE.equals(orderAmendmentSettings.getNstChange()))
      predicates.add(cb.equal(root.get("nst"), nst));

    return cb.and(predicates.toArray(new Predicate[0]));
  }
}
