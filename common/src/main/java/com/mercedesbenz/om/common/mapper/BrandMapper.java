package com.mercedesbenz.om.common.mapper;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.entity.Country;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.OrganizationLevelBrandDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.mapper.base.Mappable;

@Mapper
public interface BrandMapper extends Mappable<Brand, BrandDto> {

  BrandMapper INSTANCE = Mappers.getMapper(BrandMapper.class);


  default List<OrganizationLevelBrandDto> toOrganizationLevelResponse(List<BrandDto> brandDTOs,  String user, Map<String, String> tokenDetails) {
     
      Map<OrganizationLevel, List<BrandDto>> groupedByOrgLevel = brandDTOs.stream()
          .collect(Collectors.groupingBy(brandDTO -> brandDTO.getOrganization().getOrganizationLevel()));
      return groupedByOrgLevel.entrySet().stream()
          .map(entry -> {
        	  OrganizationLevel orgLevel = entry.getKey();
              List<BrandDto> brandsForLevel = entry.getValue();
              String policyUrl = brandsForLevel.get(0).getOrganization().getPolicyUrl();
              Country country = brandsForLevel.get(0).getOrganization().getCountry();
              CountryDto countryDto = CountryDto.builder()
                      .countryCode(country.getCountryCode())
                      .countryName(country.getCountryName())
                      .isoCountryCode(country.getIsoCountryCode())
                      .enCountryName(country.getEnCountryName())
                      .build();
              OrganizationLevelBrandDto responseDTO = new OrganizationLevelBrandDto();
              responseDTO.setOrganizationLevel(orgLevel);
              responseDTO.setPolicyUrl(policyUrl);
              responseDTO.setCountryDto(countryDto);
              responseDTO.setBrand(brandsForLevel);
              responseDTO.setUser(user);
              responseDTO.setTokenDetails(tokenDetails);
              return responseDTO;
          })
          .collect(Collectors.toList());
  }
}
