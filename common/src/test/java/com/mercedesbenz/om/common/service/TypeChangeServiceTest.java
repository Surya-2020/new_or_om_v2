package com.mercedesbenz.om.common.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.PortfolioOptionalCodesDto;
import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.HealingInformationDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.EngineDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.technicalconfiguration.TransmissionDto;
import com.mercedesbenz.om.common.dto.notification.BrandDto;
import com.mercedesbenz.om.common.dto.notification.masterdata.MasterDataDto;
import com.mercedesbenz.om.common.dto.page.PageDto;
import com.mercedesbenz.om.common.dto.page.PageableRequest;
import com.mercedesbenz.om.common.dto.page.SortDto;
import com.mercedesbenz.om.common.dto.session.PortfolioCreateOrEditRequest;
import com.mercedesbenz.om.common.entity.*;
import com.mercedesbenz.om.common.enumeration.MasterDataType;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.property.OptionalCodesProperty;
import com.mercedesbenz.om.common.repository.*;
import com.mercedesbenz.om.common.service.impl.MasterDataServiceImpl;
import com.mercedesbenz.om.common.service.impl.OrderAmendmentSettingsServiceImpl;
import com.mercedesbenz.om.common.service.impl.TypeChangeServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Executors;

import static com.mercedesbenz.om.common.util.OmConstants.*;
import static java.lang.Boolean.TRUE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TypeChangeServiceTest {
  @Mock
  private MasterDataRepository masterDataRepository;
  @Mock
  private MasterDataService masterDataService;
  @Mock
  private OrderAmendmentSettingsService amendmentSettingsService;
  @InjectMocks
  private TypeChangeServiceImpl typeChangeService;
  private static final long ID = 1111_1111L;
  private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
  private static final Double DISCOUNT_EQUIPMENT = 101.0d;
  private static final Boolean AVAILABLE_TO_ORDER = TRUE;
  private static final LocalDate LOCAL_DATE = LocalDate.of(2023, 3, 22);
  private static final long BRAND_ID = 1L;


  @Test
  void shouldreturnMdPortfolios() {
    when(amendmentSettingsService.getOrderAmendmentSettings(9L)).thenReturn(orderAmendmentMock());
    when(masterDataRepository.getTypeChangePortfolios(any(MasterData.class), anyLong(), any(MasterDataType.class),anyBoolean(), any(), any())).thenReturn(mddMock());
    var result = typeChangeService.getTypeChangePortfolios(
            mdMock(), 9L, MasterDataType.SALES_TYPES,true,getPageableRequest());
    assertEquals(result.getTotalElements(), 1);
    assertEquals(result.getContent().get(0).getId(), ID);
  }

  @Test
  void shouldReturnFilters() {
    when(amendmentSettingsService.getOrderAmendmentSettings(9L)).thenReturn(orderAmendmentMock());
    when(masterDataService.fetchPortfolioByPortfolioIdAndBrandId(1111,9L)).thenReturn(mdMock());
    when(masterDataRepository.getTypeChangeFilters(any(MasterData.class), anyString(),
            any(MasterDataType.class),anyBoolean(), anyLong(), any()))
            .thenReturn(List.of("val1", "val2"));
    var result = typeChangeService.getTypeChangeFilters(
            1111, "name", MasterDataType.SALES_TYPES,true,9L);
    assertEquals(result.size(), 2);
  }

  private Page<MasterData> mddMock() {
    return new PageImpl<>(List.of(mdMock()));
  }

  private PageableRequest getPageableRequest() {
    var sortDto = SortDto.builder()
            .field("orderDate")
            .order(false)
            .build();
    var pageDto = new PageDto();
    pageDto.setPageNumber(0);
    pageDto.setPageSize(50);
    return PageableRequest.builder()
            .pageable(pageDto)
            .searchValue("")
            .sorting(sortDto)
            .build();
  }

  private MasterData mdMock() {
    return MasterData.builder()
            .id(ID)
            .discountBaseVehicle(DISCOUNT_BASE_VEHICLE)
            .discountEquipment(DISCOUNT_EQUIPMENT)
            .availableToOrder(AVAILABLE_TO_ORDER)
            .active(ACTIVE)
            .brand(Brand.builder()
                    .id(BRAND_ID)
                    .active(ACTIVE)
                    .build())
            .validFrom(LOCAL_DATE)
            .validTo(LOCAL_DATE)
            .configurationDate(LOCAL_DATE)
            .configuration(Configuration.builder()
                    .active(ACTIVE)
                    .build())
            .build();
  }

  private OrderAmendmentSettings orderAmendmentMock() {
    return OrderAmendmentSettings.builder()
            .id(1L)
            .brand(Brand.builder().id(9L).build())
            .deltaWeightChange(false)
            .colorCodeChange(false)
            .optionsCodeChange(false)
            .configurationFreezePoint(-14)
            .externalOrderIdChange(false)
            .customerInfoFreezePoint(-14)
            .nstChange(false)
            .steeringChange(false)
            .wheelbaseChange(false)
            .typeFreezePoint(-14)
            .build();
  }
}
