package com.mercedesbenz.om.common.dto;

import static com.mercedesbenz.om.common.util.OmConstants.M;
import static com.mercedesbenz.om.common.util.OmConstants.PLUS;
import static com.mercedesbenz.om.common.util.OmConstants.SR0;
import static com.mercedesbenz.om.common.util.OmConstants.SR1;
import static com.mercedesbenz.om.common.util.OmConstants.VS11;
import static com.mercedesbenz.om.common.util.OmConstants.VS20;
import static com.mercedesbenz.om.common.util.OmConstants.VS30;
import static java.lang.String.join;

import com.mercedesbenz.om.common.dto.ccsconfiguration.ModelCodes;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SalesRefConfigurationDto;
import com.mercedesbenz.om.common.util.PriceUtils;
import java.util.List;
import java.util.function.Predicate;

public record Model(String range,
                    String baumuster,
                    String nst,
                    String salesReferenceName,
                    List<String> typeRestrictions,
                    String basePrice,
                    String typeRestrictionsString) {

  public static Model parse(SalesRefConfigurationDto source) {
    var priceInfo = source.getPriceInformation();
    var productStructureName = source.getProductStructure()
                                     .getName();
    var modelCodes = source.getModelCodes();
    Predicate<ModelCodes> typeRestrictionPredicate = switch (productStructureName) {
      case VS20, VS30 -> entry -> SR1.equals(entry.getSalesReference());
      case VS11 -> entry -> SR0.equals(entry.getSalesReference()) && entry.getModelCode()
                                                                          .startsWith(M);
      default -> throw new IllegalStateException("Unexpected value: " + productStructureName);
    };
    var typeRestrictions = modelCodes.stream()
                                     .filter(typeRestrictionPredicate)
                                     .map(ModelCodes::getModelCode)
                                     .toList();
    return new Model(productStructureName,
        source.getBaumuster(),
        source.getNationalSalesType(),
        source.getName(),
        typeRestrictions,
        PriceUtils.formatToGermanWithThousandsSeparator(priceInfo.getNetPrice(),
            priceInfo.getCurrency()),
        join(PLUS, typeRestrictions));
  }

}

