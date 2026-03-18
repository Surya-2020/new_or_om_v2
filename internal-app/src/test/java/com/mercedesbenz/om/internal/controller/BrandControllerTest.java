package com.mercedesbenz.om.internal.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.config.GsonConfig;
import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.CountryDto;
import com.mercedesbenz.om.common.dto.OrganizationLevelBrandDto;
import com.mercedesbenz.om.common.dto.request.IdSetRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.common.view.provider.impl.BaseViewService;
import com.mercedesbenz.om.internal.common.AbstractControllerTest;
import com.mercedesbenz.om.internal.config.MockedDataSource;
import com.mercedesbenz.om.internal.contoller.BrandController;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = {MockedDataSource.class, GsonConfig.class})
class BrandControllerTest extends AbstractControllerTest {


  public static final String API_BRAND_V_1 = "/api/brand/v1";
  private static final String JSON_PATCH = """
       [
           {"op":"replace","path":"/orderLeadTime","value":"int value"}
       ]
      """;
  public static final String NST_PREFIX = "E";
  public static final String CUSTOMER_NUMBER = "111_EU-om";
  private static final long ID = 1111_1111L;
  private static final String NAME = "Eura Mobil";
  private static final OrganizationLevel ORG_LEVEL = OrganizationLevel.DE;
  private static final long NOT_EXISTING_ID = -999999L;
  private static final String USER = "SYSTEM";
  private static final String PUBLIC_URL = "publicURL";

  @Autowired
  private final Gson gson = new Gson();
  @Mock
  private Environment environment;
  @Mock
  private AuthorityHelper authorityHelper;
  @Mock
  private BrandService brandService;
  @Mock
  private BaseViewService viewService;

  @Override
  public Object getController() {
    return new BrandController(environment, authorityHelper, brandService, viewService);
  }

  @Test
  void allTest() throws Exception {
    var mock = mock();
    var mockDto = getBrandDto();
    var response = List.of(mock);
    var brandDto = List.of(mockDto);
    var orgDto = new OrganizationLevelBrandDto(ORG_LEVEL,new HashMap<String, String>(), PUBLIC_URL, new CountryDto(),brandDto, USER);
    var orgResponse = List.of(orgDto);
    when(environment.getActiveProfiles())
        .thenReturn(new String[]{"insecure"});
    when(brandService.all(anyBoolean()))
        .thenReturn(response);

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
    var orgDto = new OrganizationLevelBrandDto(ORG_LEVEL, new HashMap<String, String>(), PUBLIC_URL, new CountryDto(), brandDto, USER);
    var orgResponse = List.of(orgDto);
    var authorities = getAuthorities();
    when(environment.getActiveProfiles())
        .thenReturn(new String[0]);
    when(authorityHelper.extractBrandsPerAuthorities())
        .thenReturn(authorities);
    when(brandService.all(anyBoolean()))
        .thenReturn(response);

    mockMvc.perform(get(API_BRAND_V_1)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(orgResponse.size()));
  }

  @Test
  void findByIdTest() throws Exception {
    var mock = mock();
    when(brandService.findById(ID))
        .thenReturn(mock);
    mockMvc.perform(get(API_BRAND_V_1 + "/"+ID)
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.customerNumber").value(mock.getCustomerNumber()))
           .andExpect(jsonPath("$.nstPrefixes[0]").value(mock.getNstPrefixes()
                                                             .get(0)));
  }

  @Test
  void createTest() throws Exception {
    var mock = mock();
    var captor = ArgumentCaptor.forClass(Brand.class);

    when(brandService.create(captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(post(API_BRAND_V_1)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isCreated())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.customerNumber").value(mock.getCustomerNumber()))
           .andExpect(jsonPath("$.nstPrefixes[0]").value(mock.getNstPrefixes()
                                                             .get(0)))
           .andExpect(jsonPath("$.active").value(String.valueOf(OmConstants.ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getName(), captor.getValue()
                                       .getName());
    assertEquals(mock.getCustomerNumber(), captor.getValue()
                                                 .getCustomerNumber());
    assertEquals(mock.getNstPrefixes(), captor.getValue()
                                              .getNstPrefixes());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void createOrUpdateTest() throws Exception {
    var mock = mock();
    var response = List.of(mock);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<Brand>> captor = ArgumentCaptor.forClass(List.class);

    when(brandService.createOrUpdate(captor.capture()))
        .thenReturn(response);

    mockMvc.perform(post(API_BRAND_V_1 + "/create-or-update")
               .content(gson.toJson(response))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.[0].id").value(mock.getId()))
           .andExpect(jsonPath("$.[0].name").value(mock.getName()))
           .andExpect(jsonPath("$.[0].customerNumber").value(mock.getCustomerNumber()))
           .andExpect(jsonPath("$.[0].nstPrefixes[0]").value(mock.getNstPrefixes()
                                                                 .get(0)))
           .andExpect(jsonPath("$.[0].active").value(String.valueOf(OmConstants.ACTIVE)));
    assertEquals(mock.getId(), captor.getValue()
                                     .get(0)
                                     .getId());
    assertEquals(mock.getName(), captor.getValue()
                                       .get(0)
                                       .getName());
    assertEquals(mock.getCustomerNumber(), captor.getValue()
                                                 .get(0)
                                                 .getCustomerNumber());
    assertEquals(mock.getNstPrefixes(), captor.getValue()
                                              .get(0)
                                              .getNstPrefixes());
    assertEquals(mock.isActive(), captor.getValue()
                                        .get(0)
                                        .isActive());
  }

  @Test
  void updateTest() throws Exception {
    var mock = mock();
    var captor = ArgumentCaptor.forClass(Brand.class);

    when(brandService.update(eq(ID), captor.capture()))
        .thenReturn(mock);

    mockMvc.perform(put(API_BRAND_V_1 +"/"+ ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE)
               .characterEncoding(OmConstants.UTF8))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(mock.getId()))
           .andExpect(jsonPath("$.name").value(mock.getName()))
           .andExpect(jsonPath("$.customerNumber").value(mock.getCustomerNumber()))
           .andExpect(jsonPath("$.nstPrefixes[0]").value(mock.getNstPrefixes()
                                                             .get(0)))
           .andExpect(jsonPath("$.active").value(String.valueOf(OmConstants.ACTIVE)));

    assertEquals(mock.getId(), captor.getValue()
                                     .getId());
    assertEquals(mock.getName(), captor.getValue()
                                       .getName());
    assertEquals(mock.getCustomerNumber(), captor.getValue()
                                                 .getCustomerNumber());
    assertEquals(mock.getNstPrefixes(), captor.getValue()
                                              .getNstPrefixes());
    assertEquals(mock.isActive(), captor.getValue()
                                        .isActive());
  }

  @Test
  void update_NotFoundTest() throws Exception {
    var mock = mock();
    when(brandService.update(eq(NOT_EXISTING_ID), any()))
        .thenThrow(EntityNotFoundException.class);

    mockMvc.perform(put(API_BRAND_V_1 + "/"+NOT_EXISTING_ID)
               .content(gson.toJson(mock))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isNotFound());
  }

  @Test
  void deleteTest() throws Exception {
    doNothing().when(brandService)
               .deleteOrUndoByIds(List.of(ID), OmConstants.ACTIVE);

    mockMvc.perform(delete(API_BRAND_V_1)
               .param("active", String.valueOf(OmConstants.ACTIVE))
               .content(gson.toJson(new IdSetRequest<Long>(List.of(ID))))
               .contentType(MediaType.APPLICATION_JSON)
               .accept(MediaType.APPLICATION_JSON_VALUE))
           .andExpect(status().isOk());
  }

  @Test
  void testPatchEndpointWithEmptyRequest() throws Exception {
    var mock = mock();
    when(brandService.patch(anyLong(), any()))
        .thenReturn(mock);

    mockMvc.perform(patch(API_BRAND_V_1 +"/"+ ID)
               .contentType("application/json-patch+json")
               .content(JSON_PATCH))
           .andExpect(status().isOk());
    verify(brandService, times(1)).patch(anyLong(), any());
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
                   .organization(Organization.builder().organizationLevel(ORG_LEVEL).build())
                   .build();
  }

  private Map<Brand, Collection<GrantedAuthority>> getAuthorities() {
    return Map.of(mock(), List.of(new SimpleGrantedAuthority("ROLE_USER")));
  }
}
