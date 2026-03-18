package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.dto.OrganizationLevelBrandDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.exception.UserUnauthorizedException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.view.provider.impl.BaseViewService;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.BrandController;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class})
class BrandControllerTest extends AbstractControllerTest {

  public static final String API_BRAND_V_1 = "/api/brand/v1";
  public static final String NST_PREFIX = "E";
  public static final String CUSTOMER_NUMBER = "111_EU-om";
  private static final OrganizationLevel ORG_LEVEL = OrganizationLevel.DE;
  private static final String USER = "SYSTEM";
  private static final String PUBLIC_URL = "publicURL";
  private static final long ID = 1111_1111L;
  private static final String NAME = "Eura Mobil";

  @Mock
  private Environment environment;
  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private BrandService brandService;
  @Mock
  private BaseViewService viewService;

  @Autowired
  private MockData mockData;


  @Override
  public Object getController() {
    return new BrandController(environment, authorityHelper, brandService, viewService);
  }

  @Test
  void allTest() throws Exception {
    Brand mock = mockData.getBrand();
    List<Brand> response = List.of(mock);
    List<BrandDto> brandDto = List.of(mockData.getBrandDto());
    OrganizationLevelBrandDto orgDto = new OrganizationLevelBrandDto(ORG_LEVEL,new HashMap<String, String>() ,PUBLIC_URL, new CountryDto(), brandDto, USER);
    List<OrganizationLevelBrandDto> orgResponse = List.of(orgDto);
    when(environment.getActiveProfiles())
        .thenReturn(new String[]{"insecure"});
    when(brandService.all(anyBoolean()))
        .thenReturn(response);
    when(viewService.getApplicableViews(anyLong()))
        .thenReturn(List.of());
    mockMvc.perform(get(API_BRAND_V_1)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(orgResponse.size()))
           .andExpect(jsonPath("$[0].organizationLevel").value(orgResponse.get(0)
                                                                          .getOrganizationLevel()
                                                                          .name()))
           .andExpect(jsonPath("$[0].brand[0].id").value(orgResponse.get(0)
                                                                    .getBrand()
                                                                    .get(0)
                                                                    .getId()))
           .andExpect(jsonPath("$[0].brand[0].name").value(orgResponse.get(0)
                                                                      .getBrand()
                                                                      .get(0)
                                                                      .getName()));
  }
  
  @Test
  void allTest_Secure() throws Exception {
    var mock = mock();
    var mockDto = getBrandDto();
    var response = List.of(mock);
    var brandDto = List.of(mockDto);
    var orgDto = new OrganizationLevelBrandDto(ORG_LEVEL,new HashMap<String, String>(), PUBLIC_URL, new CountryDto(), brandDto, USER);
    var orgResponse = List.of(orgDto);
    var authorities = getAuthorities();
    when(environment.getActiveProfiles())
        .thenReturn(new String[0]);
    when(authorityHelper.extractBrandsPerAuthorities())
        .thenReturn(authorities);
    when(brandService.all(anyBoolean()))
        .thenReturn(response);
    when(viewService.getApplicableViews(anyLong()))
        .thenReturn(List.of());

    mockMvc.perform(get(API_BRAND_V_1)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(orgResponse.size()));
  }
  
  private Brand mock() {
	    return Brand.builder()
	                .id(ID)
	                .name(NAME)
	                .nstPrefixes(List.of(NST_PREFIX))
	                .customerNumber(CUSTOMER_NUMBER)
	                .active(OmConstants.ACTIVE)
	                .organization(Organization.builder()
                            .organizationLevel(ORG_LEVEL)
                            .country(Country.builder()
                                    .countryCode("080")
                                    .countryName("DE")
                                    .build())
                            .build())
	                .build();
	  }
  
  private BrandDto getBrandDto() {
	    return BrandDto.builder()
	                   .id(ID)
	                   .name(NAME)
	                   .nstPrefixes(List.of(NST_PREFIX))
	                   .customerNumber(CUSTOMER_NUMBER)
	                   .active(OmConstants.ACTIVE)
	                   .organization(Organization.builder()
                               .organizationLevel(ORG_LEVEL)
                               .country(Country.builder()
                                       .countryCode("080")
                                       .countryName("DE")
                                       .build())
                               .build())
	                   .build();
	  }
  
  private Map<Brand, Collection<GrantedAuthority>> getAuthorities() {
	    return Map.of(mock(), List.of(new SimpleGrantedAuthority("ROLE_USER")));
	  }

  @Test
  void allTest_Secure_MultipleBrandsAllRolesEmpty_ShouldThrowUnauthorizedException() throws Exception {
    var mock1 = mock();
    var mock2 = Brand.builder()
                .id(2222_2222L)
                .name("Test Brand 2")
                .nstPrefixes(List.of("T"))
                .customerNumber("222_EU-om")
                .active(OmConstants.ACTIVE)
                .organization(Organization.builder()
                            .organizationLevel(ORG_LEVEL)
                            .country(Country.builder()
                                    .countryCode("080")
                                    .countryName("DE")
                                    .build())
                            .build())
                .build();
    
    var authorities = new HashMap<Brand, Collection<GrantedAuthority>>();
    authorities.put(mock1, List.of()); // Empty roles
    authorities.put(mock2, List.of()); // Empty roles
    
    when(environment.getActiveProfiles())
        .thenReturn(new String[]{"test"}); // Not insecure profile
    when(authorityHelper.extractBrandsPerAuthorities())
        .thenReturn(authorities);
    when(viewService.getApplicableViews(anyLong()))
        .thenReturn(List.of());

    mockMvc.perform(get(API_BRAND_V_1)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isUnauthorized())
           .andExpect(result -> result.getResolvedException().getMessage().equals("Unauthorized user"));
  }

}
