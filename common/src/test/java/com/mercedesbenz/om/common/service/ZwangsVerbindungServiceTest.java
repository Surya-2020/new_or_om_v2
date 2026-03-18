package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.mercedesbenz.om.common.dto.BrandDto;
import com.mercedesbenz.om.common.dto.BrandIdDto;
import com.mercedesbenz.om.common.dto.CodesDto;
import com.mercedesbenz.om.common.dto.ZwangsVerbindungDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.ZwangsVerbindung;
import com.mercedesbenz.om.common.enumeration.AbhType;
import com.mercedesbenz.om.common.mapper.ZwangsVerbindungMapper;
import com.mercedesbenz.om.common.repository.ZwangsVerbindungRepository;
import com.mercedesbenz.om.common.service.impl.ZwangsVerbindungServiceImpl;
import com.mercedesbenz.om.common.util.BaumusterUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZwangsVerbindungServiceTest {
  private static final String MB_CODE = "123a";
  private static final String BW_CODE = "456b";
  private static final String ABH_CODE = "ABC";
  private static final Double ABH_PRICE = 120.1;
  private static final String BW_DESCRIPTION = "test";
  private static final Long BRAND_ID = 4L;
  private static final Long ID = 112L;
  private static final LocalDate TODAY = LocalDate.now();
  @Mock
  private BrandService brandService;
  @Mock
  private ZwangsVerbindungRepository repository;

  @InjectMocks
  private ZwangsVerbindungServiceImpl service;

  @Test
  void whenFindAllByAbhCodeIn_thenReturnList() {
    var aCodes = Set.of("AHN", "ATC");
    var abhDetails1 = ZwangsVerbindung.builder().mbCode("GBN").build();
    var abhDetails2 = ZwangsVerbindung.builder().mbCode("UNB").build();

    when(repository.findAllByAbhCodeIn(aCodes))
        .thenReturn(List.of(abhDetails1, abhDetails2));

    var response = service.findAllByAbhCodeIn(aCodes);
    assertEquals(List.of(abhDetails1, abhDetails2), response);
  }

  @Test
  void whenFindAllAbhCodes_thenReturnList() {
    var abhDetails1 = ZwangsVerbindung.builder().abhCode("B40R").build();
    var abhDetails2 = ZwangsVerbindung.builder().abhCode("ZZK").build();

    when(repository.findAll())
            .thenReturn(List.of(abhDetails1, abhDetails2));

    var response = service.findAllABHCodes();
    assertEquals(List.of("B40R", "ZZK"), response);
  }

  @Test
  void findByABHCodeAndEmptyMBCode_thenReturnList() {
    var abhDetails = ZwangsVerbindung.builder()
            .id(100L)
            .abhCode("ZZK")
            .build();

    when(repository.findTopByAbhCodeAndMbCodeIsNull("ZZK"))
            .thenReturn(Optional.of(abhDetails));

    var response = service.findByABHCodeAndEmptyMBCode("ZZK");
    assertEquals(100L, response.getId());
  }

  @Test
  void verifyZwangsVerbindungMapping() {
    var model = zwangsVerbindungMock();
    var dto = ZwangsVerbindungMapper.INSTANCE.toDto(model);

    assertEquals(model.getAbhPrice(), dto.getAbhPrice());
    assertEquals(model.getBwCode(), dto.getBwCode());
    assertEquals(model.getMbCode(), dto.getMbCode());
    assertEquals(model.getBwDescription(), dto.getBwDescription());
  }

  private ZwangsVerbindung zwangsVerbindungMock() {
    return ZwangsVerbindung.builder()
                           .id(ID)
                           .abhCode(ABH_CODE)
                           .mbCode(MB_CODE)
                           .bwCode(BW_CODE)
                           .bwDescription(BW_DESCRIPTION)
                           .abhPrice(ABH_PRICE)
                           .brand(Brand.builder()
                                       .id(BRAND_ID)
                                       .build())
                           .active(ACTIVE)
                           .offerValidFrom(TODAY.minusDays(5L))
                           .offerValidTo(TODAY.plusDays(5L))
                           .relatedCodes(
                                   CodesDto.builder()
                                           .codes(List.of("RC1"))
                                           .build()
                           )
                           .omittedCodes(
                                   CodesDto.builder()
                                           .codes(List.of("OC1"))
                                           .build()
                           )
                           .build();
  }

  private ZwangsVerbindungDto zwangsVerbindungDtoMock() {
    return ZwangsVerbindungDto.builder()
                              .id(ID)
                              .mbCode(MB_CODE)
                              .bwCode(BW_CODE)
                              .bwDescription(BW_DESCRIPTION)
                              .abhPrice(ABH_PRICE)
                              .offerValidFrom(LocalDate.parse("2000-01-01"))
                              .offerValidTo(LocalDate.parse("2000-01-01"))
                              .brand(BrandIdDto.builder()
                                             .id(BRAND_ID)
                                             .build())
                              .build();
  }

  @Test
  void whenFindAllWithoutQuery_Case1() {
    var abhDetail = zwangsVerbindungMock();
    var abhDetails = List.of(abhDetail, abhDetail);
    when(repository.findAllByActiveEqualsAndBrandIdAndMbCodeIsNullAndQuery(ACTIVE, BRAND_ID, "AB"))
        .thenReturn(abhDetails);
    when(repository.findAllByActiveEqualsAndBrandIdAndMbCodeIsNull(ACTIVE, BRAND_ID))
            .thenReturn(abhDetails);

    var response = service.all(BRAND_ID, "AB");
    assertFalse(response.isEmpty());
    assertEquals(ID, response.get(0).getId());
    assertEquals(ABH_PRICE, response.get(0).getAbhPrice());
  }

  @Test
  void whenFindAllWithQuery_Case2() {
    when(repository.findAllByActiveEqualsAndBrandIdAndMbCodeIsNullAndQuery(ACTIVE, BRAND_ID,
            "Query"))
            .thenReturn(new ArrayList<>());
    when(repository.findAllByActiveEqualsAndBrandIdAndMbCodeIsNull(ACTIVE, BRAND_ID))
            .thenReturn(new ArrayList<>());

    var response = service.all(BRAND_ID, "Query");
    assertTrue(response.isEmpty());
  }

  @Test
  void whenFindOneById_thenReturnOne() {
    when(repository.findById(ID))
        .thenReturn(Optional.of(
            zwangsVerbindungMock()));

    var dto = service.findById(ID);
    assertEquals(ID, dto.getId());
    assertEquals(BW_CODE, dto.getBwCode());
    assertEquals(ABH_PRICE, dto.getAbhPrice());
    assertEquals(BW_DESCRIPTION, dto.getBwDescription());
  }

  @Test
  void whenCreateOne_thenReturnCreated() {
    var dto = zwangsVerbindungDtoMock();

    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .id(BRAND_ID)
                         .build());
    when(repository.save(ZwangsVerbindungMapper.INSTANCE.toModel(dto)))
        .thenReturn(zwangsVerbindungMock());

    var created = service.create(dto);
    assertEquals(ID, created.getId());
    assertEquals(ABH_PRICE, created.getAbhPrice());
    assertEquals(BW_DESCRIPTION, created.getBwDescription());
    assertEquals(BW_CODE, created.getBwCode());
  }

  @Test
  void whenUpdateOne_thenReturnUpdated() {
    var dto = zwangsVerbindungDtoMock();

    when(repository.findById(ID))
        .thenReturn(Optional.of(zwangsVerbindungMock()));
    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .build());
    when(repository.save(any()))
        .thenReturn(zwangsVerbindungMock());

    var updated = service.update(ID, dto);
    assertNotNull(updated);
    assertEquals(ID, updated.getId());
    assertEquals(ABH_PRICE, updated.getAbhPrice());
    assertEquals(BW_DESCRIPTION, updated.getBwDescription());
    assertEquals(BW_CODE, updated.getBwCode());
  }

  @Test
  void whenCreateOrUpdate_thenSaveAll() {
    var dto = zwangsVerbindungDtoMock();

    List<ZwangsVerbindungDto> dtos = List.of(dto);
    when(brandService.findById(BRAND_ID))
        .thenReturn(Brand.builder()
                         .id(BRAND_ID)
                         .build());
    when(repository.saveAll(any()))
        .thenReturn(List.of(zwangsVerbindungMock()));

    var list = service.create(dtos);
    var updated = list.get(0);
    assertEquals(ID, updated.getId());
    assertEquals(ABH_PRICE, updated.getAbhPrice());
    assertEquals(BW_DESCRIPTION, updated.getBwDescription());
    assertEquals(BW_CODE, updated.getBwCode());
  }

  @Test
  void whenDeleteOne_thenOnlyOneInteractionWithRepo() {
    var ids = List.of(ID);
    when(repository.findAllById(ids))
        .thenReturn(List.of(zwangsVerbindungMock()));

    service.deleteByIds(ids);
    verify(repository, times(1)).findAllById(ids);
    verify(repository, times(1)).saveAll(any());
    verify(repository, never()).deleteAllById(any());
  }

  @Test
  void findAllTest() {
    var abhDetails1 = ZwangsVerbindung.builder().build();
    var abhDetails2 = ZwangsVerbindung.builder().abhCode("ZZK").build();

    when(repository.findAll())
            .thenReturn(List.of(abhDetails1, abhDetails2));

    var response = service.findAll();
    assertEquals("ZZK", response.get(1).getAbhCode());
  }

  @Test
  void findAllThatMatchBaumusterTest_Case1() {
    var baumuster = "87654321";
    var date = LocalDate.now();
    var zws = List.of(
            ZwangsVerbindung.builder()
                    .baumuster("*").abhCode("abc")
                    .offerValidFrom(date.minusDays(5L))
                    .offerValidTo(date.plusDays(5L))
                    .build(),
            ZwangsVerbindung.builder()
                    .baumuster("876").abhCode("zxc")
                    .offerValidFrom(date.minusDays(5L))
                    .offerValidTo(date.plusDays(5L))
                    .build()
    );
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);
    when(repository.findAllByBaumusterInAndActive(prefixes, ACTIVE)).thenReturn(zws);

    var zwsDto = zws.stream()
            .map(ZwangsVerbindungMapper.INSTANCE::toDto)
            .toList();
    var result = service.findAllThatMatchBaumuster(baumuster, date);
    assertEquals(zwsDto.get(0)
            .getAbhPrice(), result.get(0)
            .getAbhPrice());
    assertEquals(zwsDto.size(), result.size());
    verify(repository, times(1))
            .findAllByBaumusterInAndActive(prefixes, ACTIVE);
  }

  @Test
  void findAllThatMatchBaumusterTest_Case2() {
    var baumuster = "87654321";
    var date = LocalDate.now();
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);

    var zwsWithDuplicates = List.of(
            ZwangsVerbindung.builder()
                    .baumuster("*").abhCode("abc")
                    .offerValidFrom(date.minusDays(5L))
                    .offerValidTo(date.plusDays(5L))
                    .build(),
            ZwangsVerbindung.builder()
                    .baumuster("876").abhCode("zxc")
                    .offerValidFrom(date.minusDays(5L))
                    .offerValidTo(date.plusDays(5L))
                    .build(),
            ZwangsVerbindung.builder()
                    .baumuster("8765").abhCode("abc")
                    .offerValidFrom(date.minusDays(5L))
                    .offerValidTo(date.plusDays(5L))
                    .build()
    );
    when(repository.findAllByBaumusterInAndActive(prefixes, ACTIVE))
            .thenReturn(zwsWithDuplicates);
    var result = service.findAllThatMatchBaumuster(baumuster, date);
    assertTrue(result.isEmpty());
    verify(repository, times(1))
            .findAllByBaumusterInAndActive(prefixes, ACTIVE);
  }

  @Test
  void findAllThatMatchBaumusterAndOrderAvailableTest_Case1() {
    var baumuster = "87654321";
    var zws = List.of(
            ZwangsVerbindung.builder().baumuster("*").abhCode("abc").build(),
            ZwangsVerbindung.builder().baumuster("876").abhCode("zxc").build()
    );
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);
    when(repository.findAllByBaumusterInAndActiveAndOrderAvailable(prefixes, ACTIVE,
        ACTIVE)).thenReturn(zws);

    var zwsDto = zws.stream()
                    .map(ZwangsVerbindungMapper.INSTANCE::toDto)
                    .toList();
    var result = service.findAllThatMatchBaumusterAndAbhOrderAvailable(baumuster);

    assertEquals(zwsDto.get(0).getAbhPrice(), result.get(0).getAbhPrice());
    assertEquals(zwsDto.size(), result.size());
    verify(repository, times(1))
            .findAllByBaumusterInAndActiveAndOrderAvailable(prefixes, ACTIVE, ACTIVE);
  }

  @Test
  void findAllThatMatchBaumusterAndOrderAvailableTest_Case2() {
    var baumuster = "87654321";
    var prefixes = BaumusterUtil.getAllPrefixes(baumuster);

    var zwsWithDuplicates = List.of(
            ZwangsVerbindung.builder().baumuster("*").abhCode("abc").build(),
            ZwangsVerbindung.builder().baumuster("876").abhCode("zxc").build(),
            ZwangsVerbindung.builder().baumuster("8765").abhCode("abc").build()
    );
    when(repository.findAllByBaumusterInAndActiveAndOrderAvailable(prefixes, ACTIVE,
            ACTIVE)).thenReturn(zwsWithDuplicates);
    var result = service.findAllThatMatchBaumusterAndAbhOrderAvailable(baumuster);

    assertTrue(result.isEmpty());
    verify(repository, times(1))
            .findAllByBaumusterInAndActiveAndOrderAvailable(prefixes, ACTIVE, ACTIVE);
  }

  @Test
  void findByAbhCodeAndMbCodeIsNullThatMatchBaumusterTest() {
    var abhCode = "B40R";
    var abhDetails = zwangsVerbindungMock();
    var prefixes = List.of("5", "54", "*");
    when(repository.findTopByAbhCodeAndMbCodeIsNullAndBaumusterInAndActive(
            abhCode, prefixes, ACTIVE
    )).thenReturn(Optional.of(abhDetails));

    var response = service.findByAbhCodeAndMbCodeIsNullThatMatchBaumuster(abhCode, "54");
    assertTrue(response.isPresent());
    assertEquals(abhDetails.getAbhCode(), response.get().getAbhCode());
  }

  @Test
  void findAllABHCodesByAbhTypeTest() {
    var abhDetails = zwangsVerbindungMock();
    when(repository.findAllByAbhTypeAndActive(
            AbhType.GU, ACTIVE
    )).thenReturn(List.of(abhDetails));

    var response = service.findAllABHCodesByAbhType(AbhType.GU);
    assertEquals(abhDetails.getAbhCode(), response.get(0));
  }

  @Test
  void findAllByBodyBuilderCriteriaTest() {
    var abhDetails = zwangsVerbindungMock();
    var date = LocalDate.now();
    var abhType = AbhType.GU;
    var baumuster = "54";
    var abhLegacyCodes = List.of("XX4");

    when(repository.findAllByBodyBuilderCriteria(
            abhLegacyCodes, ACTIVE, abhType, baumuster, date
    )).thenReturn(List.of(abhDetails));

    var response = service.findAllByBodyBuilderCriteria(abhLegacyCodes, abhType, baumuster, date);
    assertEquals(ABH_PRICE, response.get(ABH_CODE));
  }

  @Test
  void findMatchedAbhCodesTest() {
    var abhDetails = zwangsVerbindungMock();
    var codes = Set.of("ZZK", "XX4");
    var baumuster = "54";

    when(repository.findAllByAbhCodeInAndActiveAndOfferValidFromNotNullAndOfferValidToNotNullAndMbCodeIsNullAndBaumusterIn(
            codes, ACTIVE, List.of("5", "54", "*")
    )).thenReturn(List.of(abhDetails));

    var response = service.findMatchedAbhCodes(codes, baumuster);
    assertEquals(ABH_CODE, response.get(0));
  }

  @Test
  void isAbhCodeTest() {
    var code = "ZZK";
    when(repository.existsByAbhCode(code)).thenReturn(true);

    var response = service.isAbhCode(code);
    assertTrue(response);
  }

  @Test
  void isAbhCodeAndOrderNotAvailable() {
    var code = "ZZK";
    when(repository.existsByAbhCodeAndOrderAvailable(code, ACTIVE)).thenReturn(true);

    var response = service.isAbhCodeAndOrderNotAvailable(code, ACTIVE);
    assertTrue(response);
  }

  @Test
  void should_throwExceptionWhenFoundCodesDoNotCorrespondingToSearchedCodes() {
    // given
    Set<String> codes = Set.of("12", "34", "45");
    LocalDate orderDate = LocalDate.now();
    String baumuster = "baumaster";
    // when then
    IllegalStateException result =
        assertThrows(
            IllegalStateException.class,
            () -> service.findAllByAbhCodeInValidForOrder(codes, orderDate, baumuster));
    assertTrue(
        result.getMessage()
              .contains(
                  "ABH codes were match the following abh codes in zwangsverbindung table"));
  }

  @Test
  void should_throwExceptionWhenFoundCodesHaveDuplicates() {
    // given
    Set<String> codes = Set.of("12", "34", "45");
    LocalDate orderDate = LocalDate.now();
    String baumuster = "baumaster";
    ZwangsVerbindung zwangsVerbindung = ZwangsVerbindung.builder()
                                                        .offerValidFrom(orderDate)
                                                        .offerValidTo(orderDate)
                                                        .build();
    when(repository
        .findAllByMbCodeIsNullAndAbhCodeInAndActiveTrueAndOfferValidFromNotNullAndOfferValidToNotNullAndBaumusterIn(
            anySet(), any()))
        .thenReturn(List.of(zwangsVerbindung, zwangsVerbindung));
    // when then
    IllegalStateException result =
        assertThrows(
            IllegalStateException.class,
            () -> service.findAllByAbhCodeInValidForOrder(codes, orderDate, baumuster));
    assertEquals("Matched duplicated abh codes in zwangsverbindung table", result.getMessage());
  }


  @Test
  void should_findAllByAbhCodeInValidForOrderButReturnOnlyValidOne() {
    // given
    Set<String> codes = Set.of("12", "34", "45");
    LocalDate orderDate = LocalDate.parse("2023-12-03");
    String baumuster = "baumaster";
    when(repository
        .findAllByMbCodeIsNullAndAbhCodeInAndActiveTrueAndOfferValidFromNotNullAndOfferValidToNotNullAndBaumusterIn(
            anySet(), any()))
        .thenReturn(
            List.of(
                getInvalidZwangsVerbindungFor(orderDate),
                getValidZwangsVerbindungFor("34", orderDate),
                getValidZwangsVerbindungFor("45", orderDate)));
    // when
    List<ZwangsVerbindungDto> result =
        service.findAllByAbhCodeInValidForOrder(codes, orderDate, baumuster);
    // then
    assertNotNull(result);
    assertFalse(result.isEmpty());
    assertEquals(3, result.size());
  }

  @Test
  void should_getN3CodesRelatedPrice() {
    // given
    when(repository.findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(
        eq(AbhType.N3), anyList(), anyList()))
        .thenReturn(getZwangsVerbindungs());
    List<VehicleConfigurationEquipmentDto> equipmentList = getVehicleConfigurationEquipmentList();
    LocalDate orderDate = LocalDate.now();
    String baumuster = "123";
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> prefixesCaptor = ArgumentCaptor.forClass(List.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> optionsCaptor = ArgumentCaptor.forClass(List.class);

    // when
    Optional<Double> result = service.getN3CodesRelatedPrice(equipmentList, orderDate, baumuster);

    // then
    assertTrue(result.isPresent());
    verify(repository).findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(eq(AbhType.N3),
        optionsCaptor.capture(), prefixesCaptor.capture());
    List<String> capturedPrefixes = prefixesCaptor.getValue();
    List<String> capturedOptions = optionsCaptor.getValue();
    assertEquals(4, capturedPrefixes.size());
    assertThat(capturedPrefixes).contains("1", "12", "123", "*");
    assertEquals(3, capturedOptions.size());
    assertThat(capturedOptions).contains("1", "2", "3");
    assertEquals(6.0, result.get());
  }

  @Test
  void should_getEmptyResult_whenNoN3CodesExistsForGivenCodes() {
    // given
    when(repository.findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(
        eq(AbhType.N3), anyList(), anyList()))
        .thenReturn(emptyList());
    List<VehicleConfigurationEquipmentDto> equipmentList = getVehicleConfigurationEquipmentList();
    LocalDate orderDate = LocalDate.now();
    String baumuster = "123";
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> prefixesCaptor = ArgumentCaptor.forClass(List.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> optionsCaptor = ArgumentCaptor.forClass(List.class);

    // when
    Optional<Double> result = service.getN3CodesRelatedPrice(equipmentList, orderDate, baumuster);

    // then
    assertTrue(result.isEmpty());
    verify(repository).findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(eq(AbhType.N3),
        optionsCaptor.capture(), prefixesCaptor.capture());
    List<String> capturedPrefixes = prefixesCaptor.getValue();
    List<String> capturedOptions = optionsCaptor.getValue();
    assertEquals(4, capturedPrefixes.size());
    assertThat(capturedPrefixes).contains("1", "12", "123", "*");
    assertEquals(3, capturedOptions.size());
    assertThat(capturedOptions).contains("1", "2", "3");
  }

  @Test
  void should_getN3CodesRelatedPrices() {
    var abhDetails = getZwangsVerbindungs();
    // given
    when(repository.findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(
            eq(AbhType.N3), anyList(), anyList()))
            .thenReturn(abhDetails);
    List<VehicleConfigurationEquipmentDto> equipmentList = getVehicleConfigurationEquipmentList();
    LocalDate orderDate = LocalDate.now();
    String baumuster = "123";
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> prefixesCaptor = ArgumentCaptor.forClass(List.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<String>> optionsCaptor = ArgumentCaptor.forClass(List.class);

    // when
    var result = service.getN3CodesRelatedPrices(equipmentList, orderDate, baumuster);

    // then
    assertEquals(3, result.size());
    verify(repository).findAllByAbhTypeIsAndAbhCodeInAndActiveIsTrueAndBaumusterIn(eq(AbhType.N3),
            optionsCaptor.capture(), prefixesCaptor.capture());
    List<String> capturedPrefixes = prefixesCaptor.getValue();
    List<String> capturedOptions = optionsCaptor.getValue();
    assertEquals(4, capturedPrefixes.size());
    assertThat(capturedPrefixes).contains("1", "12", "123", "*");
    assertEquals(3, capturedOptions.size());
    assertThat(capturedOptions).contains("1", "2", "3");
    assertEquals("2", result.get(1).code());
  }

  @Test
  void findMatchedEntitiesTest() {
    var abhDetails = zwangsVerbindungMock();
    abhDetails.setMbCode(null);
    abhDetails.setOrderAvailable(ACTIVE);
    var codes = Set.of("ZZK", "XX4");
    var baumuster = "54";

    when(repository.findAllByAbhCodeInAndActiveAndOfferValidFromNotNullAndOfferValidToNotNullAndMbCodeIsNullAndBaumusterIn(
            codes, ACTIVE, List.of("5", "54", "*")
    )).thenReturn(List.of(abhDetails));

    var response = service.findMatchedEntities(codes, baumuster);
    assertEquals(ABH_CODE, response.get(0).getAbhCode());
  }

  @Test
  void toggleTest() {
    var dto = zwangsVerbindungDtoMock();
    dto.setOrderAvailable(true);

    var abhDetails = zwangsVerbindungMock();
    var brand = abhDetails.getBrand();
    when(brandService.findById(BRAND_ID))
            .thenReturn(brand);
    when(repository.save(any()))
            .thenReturn(abhDetails);

    var response = service.toggle(List.of(dto));
    assertEquals(ABH_CODE, response.get(0).getAbhCode());
    var captor = ArgumentCaptor.forClass(ZwangsVerbindung.class);
    verify(repository, times(1))
            .save(captor.capture());
    assertFalse(captor.getValue().getOrderAvailable());
  }

  @Test
  void findAllByAbhIdTest() {
    var abhDetails = zwangsVerbindungMock();
    when(repository.findByAbhId(ABH_CODE))
            .thenReturn(List.of(abhDetails));

    var response = service.findAllByAbhId(ABH_CODE);
    assertEquals(ABH_CODE, response.get(0).getAbhCode());
  }

  private static List<ZwangsVerbindung> getZwangsVerbindungs() {
    LocalDate now = LocalDate.now();
    ZwangsVerbindung r1 = ZwangsVerbindung.builder()
                                          .abhCode("1")
                                          .abhPrice(1.0)
                                          .offerValidFrom(now)
                                          .offerValidTo(now)
                                          .build();
    ZwangsVerbindung r2 = ZwangsVerbindung.builder()
                                          .abhCode("2")
                                          .abhPrice(2.0)
                                          .offerValidFrom(now)
                                          .offerValidTo(now)
                                          .build();
    ZwangsVerbindung r3 = ZwangsVerbindung.builder()
                                          .abhCode("3")
                                          .abhPrice(3.0)
                                          .offerValidFrom(now)
                                          .offerValidTo(now)
                                          .build();
    ZwangsVerbindung r4 = ZwangsVerbindung.builder()
                                          .abhCode("3")
                                          .abhPrice(3.0)
                                          .offerValidFrom(now.minusDays(100))
                                          .offerValidTo(now.minusDays(100))
                                          .build();
    return List.of(r1, r2, r3, r4);
  }

  private static List<VehicleConfigurationEquipmentDto> getVehicleConfigurationEquipmentList() {
    VehicleConfigurationEquipmentDto vc1 = getVehicleConfigurationEquipmentFor("1");
    VehicleConfigurationEquipmentDto vc2 = getVehicleConfigurationEquipmentFor("2");
    VehicleConfigurationEquipmentDto vc3 = getVehicleConfigurationEquipmentFor("3");
    return List.of(vc1, vc2, vc3);
  }

  private static VehicleConfigurationEquipmentDto getVehicleConfigurationEquipmentFor(
      String number) {
    return VehicleConfigurationEquipmentDto.builder()
                                           .code(number)
                                           .build();
  }

  private static ZwangsVerbindung getInvalidZwangsVerbindungFor(
      LocalDate localDate) {
    return ZwangsVerbindung.builder()
                           .abhCode("12")
                           .offerValidFrom(localDate.minusDays(10))
                           .offerDate(localDate)
                           .offerValidTo(localDate.plusDays(10))
                           .build();
  }

  private static ZwangsVerbindung getValidZwangsVerbindungFor(String number, LocalDate localDate) {
    return ZwangsVerbindung.builder()
                           .abhCode(number)
                           .offerValidFrom(localDate)
                           .offerDate(localDate)
                           .offerValidTo(LocalDate.parse("2023-12-23"))
                           .build();
  }
}
