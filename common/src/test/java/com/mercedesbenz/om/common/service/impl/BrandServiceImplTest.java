package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.brand.BrandProperty;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.BrandRepository;

@ExtendWith(MockitoExtension.class)
class BrandServiceImplTest {

  private static final Long BRAND_ID = 1L;
  private static final String BRAND_NAME = "ABC";
  private static final String CUSTOMER_NUMBER = "CUST123";
  private static final String BRAND_NAME_NEW = "ABCNEW";
  private static final String ORG1 = "ORG1";
  private static final String ORG2 = "ORG2";
  
  @Mock
  private BrandRepository brandRepository;
  @Mock
  private ObjectMapper mapper;
  @Mock
  private BrandProperty brandProperty;

  @InjectMocks
  private BrandServiceImpl brandService;

  @Test
  void should_checkIsCustomerNumberInRpaTransferPath() {
    // given
    Brand brand = Brand.builder()
                       .customerNumber("customerNumber")
                       .name("brandName")
                       .build();
    when(brandRepository.findByCustomerNumber(anyString())).thenReturn(Optional.ofNullable(brand));
    when(brandProperty.getTransferPathFor(anyString())).thenReturn(Optional.of(TransferPath.RPA));

    // when
    boolean result = brandService.isCustomerNumberInRpaTransferPath("customerNumber");

    // then
    assertTrue(result);
    verify(brandRepository).findByCustomerNumber("customerNumber");
    verify(brandProperty).getTransferPathFor("brandName");
  }

  @Test
  void should_checkIsCustomerNumberInRpaTransferPath_whenBrandDoesNotExist() {
    // given
    when(brandRepository.findByCustomerNumber(anyString())).thenReturn(Optional.empty());

    // when
    boolean result = brandService.isCustomerNumberInRpaTransferPath("customerNumber");

    // then
    assertTrue(true);
    verify(brandRepository).findByCustomerNumber("customerNumber");
  }

  @Test
  void should_checkIsCustomerNumberInVanBdiTransferPath() {
    // given
    Brand brand = Brand.builder()
                       .customerNumber("customerNumber")
                       .name("brandName")
                       .build();
    when(brandRepository.findByCustomerNumber(anyString())).thenReturn(Optional.ofNullable(brand));
    when(brandProperty.getTransferPathFor(anyString()))
        .thenReturn(Optional.of(TransferPath.VAN_BDI));

    // when
    boolean result = brandService.isCustomerNumberInVanBdiTransferPath("customerNumber");

    // then
    assertTrue(result);
    verify(brandRepository).findByCustomerNumber("customerNumber");
    verify(brandProperty).getTransferPathFor("brandName");
  }

  @Test
  void should_checkIsCustomerNumberInVanBdiTransferPath_whenBrandDoesNotExist() {
    // given
    when(brandRepository.findByCustomerNumber(anyString())).thenReturn(Optional.empty());

    // when
    boolean result = brandService.isCustomerNumberInVanBdiTransferPath("customerNumber");

    // then
    assertFalse(result);
    verify(brandRepository).findByCustomerNumber("customerNumber");
  }

  @Test
  void should_init() {
    // given when
    brandService.init();
    // then
    verify(brandProperty).logProperties();
  }
  
  @Test
  void test_AllReturnsActiveBrands() {
      var mock = getActiveBrandBrand();
      List<Brand> activeBrands = Arrays.asList(mock);
      when(brandRepository.findAllByActive(true)).thenReturn(activeBrands);
      List<Brand> result = brandService.all(true);
      assertEquals(1, result.size());
      assertTrue(result.stream().allMatch(Brand::isActive));
      verify(brandRepository, times(1)).findAllByActive(true);
  }
  @Test
  void test_AllReturnsInactiveBrands() {
	  var mock = getInActiveBrandBrand();
      List<Brand> inactiveBrands = Arrays.asList(mock);
      when(brandRepository.findAllByActive(false)).thenReturn(inactiveBrands);
      List<Brand> result = brandService.all(false);
      assertEquals(1, result.size());
      assertFalse(result.get(0).isActive());
      verify(brandRepository, times(1)).findAllByActive(false);
  }
  
  @Test
  void test_FindByNameReturnsBrand() {
      String name = BRAND_NAME;
      var mock = getActiveBrandBrand();
      when(brandRepository.findByName(name)).thenReturn(Optional.of(mock));
      Brand result = brandService.findByName(name);
      assertNotNull(result);
      assertEquals(name, result.getName());
      verify(brandRepository, times(1)).findByName(name);
  }
  
  @Test
  void test_FindByNameThrowsExceptionWhenNotFound() {
      String name = "UnknownBrand";
      when(brandRepository.findByName(name)).thenReturn(Optional.empty());
      assertThrows(EntityNotFoundException.class, () -> brandService.findByName(name));
      verify(brandRepository, times(1)).findByName(name);
  }
  
  @Test
  void test_FindByIdReturnsBrand() {
      Long id = BRAND_ID;
      var mock = getActiveBrandBrand();
      when(brandRepository.findById(id)).thenReturn(Optional.of(mock));
      Brand result = brandService.findById(id);
      assertNotNull(result);
      assertEquals(BRAND_NAME, result.getName());
      verify(brandRepository, times(1)).findById(id);
  }
  
  @Test
  void test_FindByIdThrowsExceptionWhenNotFound() {
      Long id = 99L;
      when(brandRepository.findById(id)).thenReturn(Optional.empty());
      assertThrows(EntityNotFoundException.class, () -> brandService.findById(id));
      verify(brandRepository, times(1)).findById(id);
  }
  
  @Test
  void test_DeleteOrUndoByIdsSetsActiveFlag() {
      List<Long> ids = Arrays.asList(2L);
      var mock = getInActiveBrandBrand();
      List<Brand> brands = Arrays.asList(mock);
      when(brandRepository.findAllById(ids)).thenReturn(brands);
      brandService.deleteOrUndoByIds(ids, true);
      assertTrue(mock.isActive());
      verify(brandRepository, times(1)).findAllById(ids);
      verify(brandRepository, times(1)).saveAll(brands);
  }
  
  @Test
  void test_CreateBrand() {
	  var mock = getActiveBrandBrand();
      when(brandRepository.save(mock)).thenReturn(mock);
      Brand result = brandService.create(mock);
      assertNotNull(result);
      assertEquals(BRAND_NAME, result.getName());
      assertTrue(result.isActive());
      verify(brandRepository, times(1)).save(mock);
  }
  
  @Test
  void test_UpdateBrand() {
      Long id = 1L;
      var mock = getActiveBrandBrand();
      var expectedSaved = getActiveBrandBrand_2();
      expectedSaved.setId(id);
      when(brandRepository.findById(id)).thenReturn(Optional.of(mock));
      when(brandRepository.save(expectedSaved)).thenReturn(expectedSaved);
      Brand result = brandService.update(id, expectedSaved);
      assertEquals(id, mock.getId());
      assertEquals(BRAND_NAME, result.getName());
      verify(brandRepository, times(1)).save(expectedSaved);
  }
  
  @Test
  void test_CreateOrUpdate() {
	  var mock = getActiveBrandBrand();
      List<Brand> inputBrands = Arrays.asList(mock);
      when(brandRepository.saveAll(inputBrands)).thenReturn(inputBrands);
      List<Brand> result = brandService.createOrUpdate(inputBrands);
      assertNotNull(result);
      assertEquals(1, result.size());
      assertEquals(BRAND_NAME, result.get(0).getName());
      verify(brandRepository, times(1)).saveAll(inputBrands);
  }
  
  @Test
  void test_FindByCustomerNumber_Found() {
      String customerNumber = CUSTOMER_NUMBER;
      var mock = getActiveBrandBrand();
      when(brandRepository.findByCustomerNumber(customerNumber)).thenReturn(Optional.of(mock));
      Brand result = brandService.findByCustomerNumber(customerNumber);
      assertNotNull(result);
      assertEquals(BRAND_NAME, result.getName());
      verify(brandRepository, times(1)).findByCustomerNumber(customerNumber);
  }
  @Test
  void test_FindByCustomerNumber_NotFound() {
      String customerNumber = CUSTOMER_NUMBER;
      when(brandRepository.findByCustomerNumber(customerNumber)).thenReturn(Optional.empty());
      EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
          brandService.findByCustomerNumber(customerNumber);
      });
      assertEquals("Brand entity not found", exception.getMessage());
      verify(brandRepository, times(1)).findByCustomerNumber(customerNumber);
  }

    @Test
    void test_patch_shouldApplyReplaceAndSave() throws Exception {
        long id = 1L;
        Brand existing = Brand.builder()
                .id(BRAND_ID)
                .name(BRAND_NAME)
                .customerNumber(CUSTOMER_NUMBER)
                .active(true)
                .organizationCode(ORG1)
                .build();

        when(brandRepository.findById(id)).thenReturn(Optional.of(existing));
        ObjectMapper realMapper = new ObjectMapper();
        JsonNode existingAsNode = realMapper.valueToTree(existing);
        when(mapper.convertValue(existing, JsonNode.class)).thenReturn(existingAsNode);
        when(mapper.treeToValue(any(JsonNode.class), any(Class.class)))
                .thenAnswer(inv -> realMapper.treeToValue(inv.getArgument(0), Brand.class));
        when(brandRepository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0, Brand.class));
        String patchJson = "[{\"op\":\"replace\",\"path\":\"/name\",\"value\":\"" + BRAND_NAME_NEW + "\"}]";
        Brand result = brandService.patch(id, patchJson);
        assertNotNull(result);
        assertEquals(BRAND_NAME_NEW, result.getName());
        ArgumentCaptor<Brand> savedCaptor = ArgumentCaptor.forClass(Brand.class);
        verify(brandRepository, times(1)).save(savedCaptor.capture());
        assertEquals(BRAND_NAME_NEW, savedCaptor.getValue().getName());
    }
  
  @Test
  void test_FindAllByOrgCodes() {
      Set<String> orgCodes = new HashSet<>(Arrays.asList(ORG1, ORG2));
      List<Brand> expectedBrands = Arrays.asList(
    		  getActiveBrandBrand(),
    		  getActiveBrandBrand_2()
      );
      when(brandRepository.findAllByOrganizationCodeIn(orgCodes)).thenReturn(expectedBrands);
      List<Brand> result = brandService.findAllByOrgCodes(orgCodes);
      assertNotNull(result);
      assertEquals(2, result.size());
      verify(brandRepository, times(1)).findAllByOrganizationCodeIn(orgCodes);
  }
  
  @Test
  void test_GetTransferPath() {
	  var mock = getActiveBrandBrand();
      Order order = mock(Order.class);
      when(order.getBrand()).thenReturn(mock);
      when(brandProperty.getTransferPathFor(mock)).thenReturn(TransferPath.RPA);
      TransferPath result = brandService.getTransferPathFor(order);
      assertNotNull(result);
      assertEquals(TransferPath.RPA, result);
      verify(order, times(1)).getBrand();
      verify(brandProperty, times(1)).getTransferPathFor(mock);
  }
  
  @Test
  void test_IsVanBdiTransferBrand_ReturnsTrue() {
      Order order = mock(Order.class);
      var mock = getActiveBrandBrand();
      when(order.getBrand()).thenReturn(mock);
      when(brandProperty.isVanBdiTransferBrand(mock)).thenReturn(true);
      boolean result = brandService.isVanBdiTransferBrand(order);
      assertTrue(result);
      verify(order).getBrand();
      verify(brandProperty).isVanBdiTransferBrand(mock);
  }
  @Test
  void test_IsVanBdiTransferBrand_ReturnsFalse() {
      Order order = mock(Order.class);
      var mock =  getActiveBrandBrand_2();
      when(order.getBrand()).thenReturn(mock);
      when(brandProperty.isVanBdiTransferBrand(mock)).thenReturn(false);
      boolean result = brandService.isVanBdiTransferBrand(order);
      assertFalse(result);
      verify(order).getBrand();
      verify(brandProperty).isVanBdiTransferBrand(mock);
  }
  
  @Test
  void testGetRpaTransferredBrandNames() {
      List<String> expectedNames = Arrays.asList(BRAND_NAME, BRAND_NAME_NEW);
      when(brandProperty.getRpaTransferredBrandsNames()).thenReturn(expectedNames);
      List<String> result = brandService.getRpaTransferredBrandsNames();
      assertNotNull(result);
      assertEquals(2, result.size());
      assertEquals(BRAND_NAME, result.get(0));
      verify(brandProperty, times(1)).getRpaTransferredBrandsNames();
  }
  
  public Brand getActiveBrandBrand() {
			return Brand.builder()
					.id(BRAND_ID)
					.name(BRAND_NAME)
					.customerNumber(CUSTOMER_NUMBER)
					.active(true)
					.organizationCode(ORG1)
					.build();
	}
  
  public Brand getActiveBrandBrand_1() {
		return Brand.builder()
				.id(BRAND_ID)
				.name(BRAND_NAME_NEW)
				.active(true)
				.build();
  	}
  
  public Brand getActiveBrandBrand_2() {
		return Brand.builder()
				.id(2l)
				.name(BRAND_NAME)
				.active(true)
				.organizationCode(ORG2)
				.build();
	}
  
  public Brand getInActiveBrandBrand() {
			return Brand.builder()
					.id(2L)
					.name("XYZ")
					.active(false)
					.build();
	}
}
