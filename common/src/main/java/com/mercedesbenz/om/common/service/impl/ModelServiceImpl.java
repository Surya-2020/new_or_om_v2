package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.MarketUtils.getMarket;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static java.lang.Double.parseDouble;
import static java.util.Comparator.comparing;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.empty;
import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.equalsIgnoreCase;
import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.startsWithIgnoreCase;

import com.mercedesbenz.om.common.dto.Model;
import com.mercedesbenz.om.common.dto.page.FilterDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.ModelService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record ModelServiceImpl(BrandService brandService, CcsService ccsService) implements
    ModelService {

  @Override
  public Optional<Model> loadModelByBaumusterAndNst(long brandId, String language,
      LocalDate configurationDate, String baumuster, String nst) {
    if (isEmpty(baumuster) || isEmpty(nst)) {
      return empty();
    }

    return this.loadModels(brandId, language, configurationDate)
               .stream()
               .filter(model -> equalsIgnoreCase(model.baumuster(), baumuster))
               .filter(model -> equalsIgnoreCase(model.nst(), nst))
               .findFirst();
  }

  @Override
  public List<Model> loadModels(long brandId, String language, LocalDate configurationDate) {
    return this.loadModels(brandId, language, configurationDate, null);
  }

  @Override
  public List<Model> loadModels(long brandId, String language, LocalDate configurationDate,
      PageableRequest pageableRequest) {
    var brand = brandService.findById(brandId);
    var country = brand.getParsedCountryIsoCode();
    var targetMarket = brand.getParsedTargetMarket();
    var nstPrefixes = brand.getNstPrefixes();
    var marketId = !brand.isOrganizationLevelDE() ? brand.getTargetMarket() :
            getMarket(language, country, targetMarket);
    var ccsResponse = ccsService.getModels(
        marketId, configurationDate.toString(), configurationDate.toString());
    var models = ccsResponse.stream()
                            .filter(ccsModel -> nstPrefixes.stream()
                                                           .anyMatch(
                                                               prefix -> startsWithIgnoreCase(
                                                                   ccsModel.getNationalSalesType(),
                                                                   prefix)))
                            .filter(ccsModel -> nonNull(ccsModel.getProductStructure()))
                            .map(Model::parse)
                            .sorted(comparing(Model::baumuster)
                                .thenComparing(Model::typeRestrictionsString))
                            .toList();

    return ofNullable(pageableRequest)
        .map(pr -> models.stream()
                         .filter(
                             model -> searchMatched(model, pr.getSearchValue())
                                      && filterMatched(model, pr.getFiltering())
                         )
                         .sorted(getSortColumn(pr.getSorting()))
                         .toList())
        .orElse(models);
  }

  @Override
  public List<String> getFilterOptions(long brandId, String language, LocalDate configurationDate,
      String columnName) {
    var brand = brandService.findById(brandId);
    var targetMarket = brand.getParsedTargetMarket();
    var countryIsoCode = brand.getParsedCountryIsoCode();
    var nstPrefixes = brand.getNstPrefixes();
    var marketId = !brand.isOrganizationLevelDE() ?
            brand.getTargetMarket() :
            	getMarket(language,
                        countryIsoCode,
                        targetMarket);
    var ccsResponse = ccsService.getModels( marketId,
        configurationDate.toString(), configurationDate.toString());
    var models = ccsResponse.stream()
                            .filter(ccsModel -> nstPrefixes.stream()
                                                           .anyMatch(
                                                               prefix -> startsWithIgnoreCase(
                                                                   ccsModel.getNationalSalesType(),
                                                                   prefix)))
                            .filter(ccsModel -> nonNull(ccsModel.getProductStructure()))
                            .map(Model::parse)
                            .sorted(comparing(Model::baumuster)
                                .thenComparing(Model::typeRestrictionsString))
                            .toList();
    return distinctColumnValues(models, columnName);
  }

  private List<String> distinctColumnValues(List<Model> models, String columnName) {
    if (isEmpty(models)) {
      return new ArrayList<>();
    }

    return switch (columnName) {
      case "range" -> models.stream()
                            .map(Model::range)
                            .distinct()
                            .toList();
      case "baumuster" -> models.stream()
                                .map(Model::baumuster)
                                .distinct()
                                .toList();
      case "nst" -> models.stream()
                          .map(Model::nst)
                          .distinct()
                          .toList();
      case "salesReferenceName" -> models.stream()
                                         .map(Model::salesReferenceName)
                                         .distinct()
                                         .toList();
      case "typeRestrictions" -> {
        var distinctValues = new HashSet<String>();
        models.stream()
              .map(Model::typeRestrictions)
              .filter(CollectionUtils::isNotEmpty)
              .forEach(restrictions -> {
                distinctValues.add(String.join(PLUS, restrictions));
                distinctValues.addAll(restrictions);
              });
        yield new ArrayList<>(distinctValues);
      }
      case "basePrice" -> models.stream()
                                .map(model -> parseBasePrice(model.basePrice()))
                                .distinct()
                                .toList();
      default -> null;
    };
  }

  private String parseBasePrice(String basePrice) {
    if (nonNull(basePrice) && basePrice.length() > 4) {
      basePrice = basePrice.substring(0, basePrice.length() - 4)
                           .replace(".", "")
                           .replace(",", ".");
      var basePriceValue = parseDouble(basePrice);
      return (basePriceValue % 1 == 0) ?
          String.format("%.0f", basePriceValue) :
          String.valueOf(basePriceValue);
    }
    return "0";
  }

  private boolean filterMatched(Model model, List<FilterDto> filters) {
    if (filters.isEmpty()) {
      return true;
    }

    return filters.stream()
                  .allMatch(filter -> columnFilter(model, filter));
  }

  private boolean columnFilter(Model model, FilterDto filter) {
    if (isNull(filter)) {
      return false;
    }

    return switch (filter.getColumn()) {
      case "range" -> filter.getValues()
                            .contains(model.range());
      case "baumuster" -> filter.getValues()
                                .contains(model.baumuster());
      case "nst" -> filter.getValues()
                          .contains(model.nst());
      case "salesReferenceName" -> filter.getValues()
                                         .contains(model.salesReferenceName());
      case "typeRestrictions" ->
          typeRestrictionsFilter(filter.getValues(), model.typeRestrictions());
      case "basePrice" -> basePricesFilter(filter.getValues(), model.basePrice());
      default -> false;
    };
  }

  private boolean typeRestrictionsFilter(List<String> typeRestrictionFilters,
      List<String> typeRestrictions) {
    return typeRestrictionFilters.stream()
                                 .anyMatch(
                                     typeRestrictionFilter -> typeRestrictionMatched(
                                         typeRestrictions, typeRestrictionFilter)
                                 );
  }

  private boolean basePricesFilter(List<String> basePriceFilters, String basePrice) {
    if (basePrice.length() > 4) {
      var basePriceVal = parseDouble(basePrice.substring(0, basePrice.length() - 4)
                                              .replace(".", "")
                                              .replace(",", ".")
      );

      return basePriceFilters.stream()
                             .anyMatch(basePriceFilter ->
                                 basePriceVal == parseDouble(basePriceFilter));
    }
    return false;
  }

  private boolean searchMatched(Model model, String searchValue) {
    if (searchValue.isEmpty()) {
      return true;
    }

    searchValue = searchValue.toLowerCase();
    return model.range()
                .toLowerCase()
                .contains(searchValue) ||
           model.baumuster()
                .toLowerCase()
                .contains(searchValue) ||
           model.nst()
                .toLowerCase()
                .contains(searchValue) ||
           model.salesReferenceName()
                .toLowerCase()
                .contains(searchValue) ||
           basePriceMatched(model.basePrice(), searchValue) ||
           typeRestrictionMatched(model.typeRestrictions(), searchValue);
  }

  private boolean basePriceMatched(String price, String searchValue) {
    if (nonNull(price) && price.length() > 4) {
      return price.substring(0, price.length() - 4)
                  .replace(".", "")
                  .replace(",", ".")
                  .contains(searchValue);
    }
    return false;
  }

  private boolean typeRestrictionMatched(List<String> typeRestrictions, String searchValue) {
    if (typeRestrictions.isEmpty()) {
      return false;
    }

    var lowerCaseTypeRestrictions = typeRestrictions.stream()
                                                    .map(String::toLowerCase)
                                                    .collect(Collectors.toSet());

    if (StringUtils.contains(searchValue, PLUS)) {
      var elems = Arrays.stream(searchValue.split("\\+"))
                        .map(String::trim)
                        .map(String::toLowerCase)
                        .toList();

      return lowerCaseTypeRestrictions.containsAll(elems);
    }

    return lowerCaseTypeRestrictions.stream()
                                    .anyMatch(typeRestriction -> typeRestriction.contains(
                                        searchValue.toLowerCase()));
  }

  private Comparator<Model> getSortColumn(SortDto sort) {
    if (isNull(sort) || isEmpty(sort.getField())) {
      return comparing(Model::baumuster)
          .thenComparing(Model::typeRestrictionsString);
    }

    var sortValue = sort.getField();
    var comparator = switch (sortValue) {
      case "range" -> comparing(Model::range, String::compareToIgnoreCase);
      case "baumuster" -> comparing(Model::baumuster, String::compareToIgnoreCase);
      case "nst" -> comparing(Model::nst, String::compareToIgnoreCase);
      case "salesReferenceName" -> comparing(Model::salesReferenceName, String::compareToIgnoreCase);
      case "typeRestrictions" -> comparing(Model::typeRestrictionsString, String::compareToIgnoreCase);
      case "basePrice" -> basePricesComparator();
      default -> comparing(Model::baumuster)
          .thenComparing(Model::typeRestrictionsString);
    };

    return sort.isOrder() ? comparator : comparator.reversed();
  }

  private Comparator<Model> basePricesComparator() {
    return (model1, model2) -> {
      var basePrice1 = model1.basePrice();
      var basePrice2 = model2.basePrice();
      if (basePrice1.length() < 4 || basePrice2.length() < 4) {
        return basePrice1.length() < 4 ? -1 : 1;
      }
      return Double.compare(parseDouble(priceFormat(basePrice1)),
          parseDouble(priceFormat(basePrice2)));
    };
  }

  private String priceFormat(String price) {
    return price.substring(0, price.length() - 4)
                .replace(".", "")
                .replace(",", ".");
  }
}

