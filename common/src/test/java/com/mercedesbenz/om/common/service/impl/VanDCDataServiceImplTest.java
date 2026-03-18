package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VanDCDataServiceImplTest {

  @Mock
  private VanDCDataRepository repository;
  @InjectMocks
  private VanDCDataServiceImpl vanDCDataService;
  @Captor
  private ArgumentCaptor<List<VanDCData>> vanDcDataListCaptor;

  @Test
  void should_getVanDcDataForCommissionNumber() {
    // given
    String commissionNumber = "commissionNumber";
    when(repository.findFirstByCommissionNumberOrderByVersionNumberDesc(commissionNumber))
        .thenReturn(Optional.of(new VanDCData()));
    // when
    Optional<VanDCDataDto> result = vanDCDataService.getFor(commissionNumber);
    // then
    assertNotNull(result);
    assertTrue(result.isPresent());
    assertEquals(VanDCDataDto.class, result.get()
                                           .getClass());
    verify(repository).findFirstByCommissionNumberOrderByVersionNumberDesc(commissionNumber);
  }

  @Test
  void should_notSaveVanDCData_whenInputIsEmpty() {
    // given
    List<VanDCDataDto> vanDCDataDtos = List.of();

    // when
    List<VanDCDataDto> result = vanDCDataService.saveRelevantVanDCReplicationData(vanDCDataDtos);

    // then
    assertEquals(vanDCDataDtos, result);
    verify(repository).saveAll(vanDcDataListCaptor.capture());
    List<VanDCData> vanDcDataListCaptorValue = vanDcDataListCaptor.getValue();
    assertTrue(vanDcDataListCaptorValue.isEmpty());
  }

//  @Test
//  void should_notSaveVanDCData_whenInputDoesNotHaveOrderingMarket() {
//    // given
//    List<VanDCDataDto> vanDCDataDtos = List.of(getVanDCDataDtoFor(null),
//        getVanDCDataDtoFor(getAfab()));
//
//    // when
//    List<VanDCDataDto> result = vanDCDataService.saveRelevantVanDCReplicationData(vanDCDataDtos);
//
//    // then
//    verify(repository).saveAll(vanDcDataListCaptor.capture());
//    List<VanDCData> vanDcDataListCaptorValue = vanDcDataListCaptor.getValue();
//    assertTrue(result.isEmpty());
//    assertTrue(vanDcDataListCaptorValue.isEmpty());
//  }

  @Test
  void should_notSaveVanDCData_whenInputOrderingMarketIsNotInScope() {
    // given
    List<VanDCDataDto> vanDCDataDtos = Stream.of("508", "506", "501", "500")
                                             .map(VanDCDataServiceImplTest::getAfabFor)
                                             .map(VanDCDataServiceImplTest::getVanDCDataDtoFor)
                                             .toList();

    // when
    List<VanDCDataDto> result = vanDCDataService.saveRelevantVanDCReplicationData(vanDCDataDtos);

    // then
    verify(repository).saveAll(vanDcDataListCaptor.capture());
    List<VanDCData> vanDcDataListCaptorValue = vanDcDataListCaptor.getValue();
    assertTrue(result.isEmpty());
    assertTrue(vanDcDataListCaptorValue.isEmpty());
  }

  @Test
  void should_saveVanDCData_whenInputOrderingMarketIsInScope() {
    // given
    List<VanDCDataDto> vanDCDataDtos = Stream.of("509", "507")
                                             .map(VanDCDataServiceImplTest::getAfabFor)
                                             .map(VanDCDataServiceImplTest::getVanDCDataDtoFor)
                                             .toList();

    // when
    List<VanDCDataDto> result = vanDCDataService.saveRelevantVanDCReplicationData(vanDCDataDtos);

    // then
    verify(repository).saveAll(vanDcDataListCaptor.capture());
    List<VanDCData> vanDcDataListCaptorValue = vanDcDataListCaptor.getValue();
    assertEquals(2, result.size());
    assertEquals(2, vanDcDataListCaptorValue.size());
  }

  @ParameterizedTest
  @ValueSource(strings = {"507", "509"})
  void should_saveRelevantVanBDIReplicationData(String orderingMarket) {
    // given
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(getAfabFor(orderingMarket));
    var order=Order.builder().id(1l).build();
    // when
    Optional<VanDCDataDto> result = vanDCDataService
        .saveRelevantVanBDIReplicationData(vanDCDataDto,order);
    // then
    assertTrue(result.isPresent());
    assertEquals(vanDCDataDto, result.get());
    verify(repository).save(any());
  }

  @ParameterizedTest
  @ValueSource(strings = {"507", "509"})
  void should_saveRelevantVanBDIResponseData(String orderingMarket) {
    // given
    VanDCDataDto vanDCDataDto = getVanDCDataDtoFor(getAfabFor(orderingMarket));
    // when
    var order=Order.builder().id(1l).build();
    Optional<VanDCDataDto> result = vanDCDataService
        .saveRelevantVanBDIResponseData(vanDCDataDto,order);
    // then
    assertTrue(result.isPresent());
    assertEquals(vanDCDataDto, result.get());
    verify(repository).save(any());
  }


  private static Afab getAfab() {
    return getAfabFor(null);
  }

  private static Afab getAfabFor(String market) {
    return Afab.builder()
               .orderingMarket(market)
               .consumingMarket(market)
               .commissionNumber("commissionNumber")
               .build();
  }

  private static VanDCDataDto getVanDCDataDtoFor(Afab afab) {
    return VanDCDataDto.builder()
                       .afab(afab)
                       .build();
  }
}
