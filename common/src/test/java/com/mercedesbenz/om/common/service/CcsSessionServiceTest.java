package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.bbc.HealingComponentDto;
import com.mercedesbenz.om.common.dto.bbc.HealingInformationDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigDto;
import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.*;
import com.mercedesbenz.om.common.dto.session.*;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Organization;
import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.exception.BuildabilityCheckException;
import com.mercedesbenz.om.common.service.impl.CcsSessionServiceImpl;
import com.mercedesbenz.om.common.util.ApplicationContextUtil;
import com.mercedesbenz.om.common.util.OmConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CcsSessionServiceTest {

  @Mock
  private CcsService ccsService;
  @Mock
  private ApplicationContextUtil applicationContextUtil;
  @InjectMocks
  private CcsSessionServiceImpl ccsSessionService;


  private static final String MODEL = "90763513_O5A";
  private static final String MARKET = "de_DE-OR";
  private static final String SCHEMA = "http";
  private static final String BASE_URL = "production.ccs.cloudengine.mercedes-benz.com/ccs-gw/api";
  private static final String VIEWS = "TECH";
  private static final LocalDate LOCAL_DATE_NOW = LocalDate.now();
  private static final String CONFIGURATION_DATE = LOCAL_DATE_NOW.toString();
  private static final String PRICING_DATE = LOCAL_DATE_NOW.toString();


  @Test
  void should_getAlternatives() {
    when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(mockVehicleConfigDto());

    SessionAlternatives result = ccsSessionService.buildabilityCheck(brandMock(),"vehicleId",
            LocalDate.now(), LocalDate.now(), Set.of("A", "Z"), Set.of(), Set.of(),
            List.of(SelectableOptionCodeDto.builder().code("A").build(), SelectableOptionCodeDto.builder().code("Z").build()));

    assertEquals(1, result.getAlternatives().size());
    assertEquals(1, result.getAlternatives().get(0).getAddedComponents().size());
    assertEquals(1, result.getAlternatives().get(0).getRemovedComponents().size());
    assertEquals("A", result.getAlternatives().get(0).getAddedComponents().get(0).getCode());
    assertEquals("Z", result.getAlternatives().get(0).getRemovedComponents().get(0).getCode());
  }

  @Test
  void should_getEmptyAlternatives() {
    var dto = mockVehicleConfigDto();
    dto.setHealingInformation(null);
    when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(dto);

    SessionAlternatives result = ccsSessionService.buildabilityCheck(brandMock(),"vehicleId",
            LocalDate.now(), LocalDate.now(), Set.of("A", "Z"), Set.of(), Set.of(),
            List.of(SelectableOptionCodeDto.builder().code("A").build(), SelectableOptionCodeDto.builder().code("Z").build()));

    assertEquals(0, result.getAlternatives().size());
  }

  @Test
  void should_getEmptyAddedAndRemoved() {
    var dto = mockVehicleConfigDto();
    dto.setVehicleComponents(List.of(SelectableOptionCodeDto
            .builder().code("A").hidden(true).build(), SelectableOptionCodeDto
            .builder().code("Z").hidden(true).build()));
    when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(dto);

    SessionAlternatives result = ccsSessionService.buildabilityCheck(brandMock(),"vehicleId",
            LocalDate.now(), LocalDate.now(), Set.of("A", "Z"), Set.of(), Set.of(),
            List.of(SelectableOptionCodeDto.builder().code("A").build(), SelectableOptionCodeDto.builder().code("Z").build()));

    assertEquals(0, result.getAlternatives().size());
  }

  @Test
  void should_handleConflicts_whenMandatoryRemoved() {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.DD_MM_YYYY);
    var dto = mockVehicleConfigDto();
    when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(dto);
    when(applicationContextUtil.isExternalApp()).thenReturn(true);
    RuntimeException rt = assertThrows(BuildabilityCheckException.class,
            () -> ccsSessionService.buildabilityCheck(brandMock(),"vehicleId",
            LocalDate.now(), LocalDate.now(), Set.of("A", "Z"), Set.of("Z"), Set.of(),
            List.of(SelectableOptionCodeDto.builder().code("A").build(),
                    SelectableOptionCodeDto.builder().code("Z").build())));

    assertEquals("Portfolio Model is not buildable on the selected date "+dtf.format(LocalDate.now())+
            ". Please contact your key account manager", rt.getMessage());
  }
  @Test
  void should_handleConflicts_whenInvalidAdded() {
    var dtf = DateTimeFormatter.ofPattern(OmConstants.DD_MM_YYYY);
    var dto = mockVehicleConfigDto();
    when(ccsService.getVehicleConfig(anyString(), any(), any())).thenReturn(dto);
    when(applicationContextUtil.isExternalApp()).thenReturn(true);
    RuntimeException rt = assertThrows(BuildabilityCheckException.class,
            () -> ccsSessionService.buildabilityCheck(brandMock(),"vehicleId",
                    LocalDate.now(), LocalDate.now(), Set.of("A", "Z"), Set.of(), Set.of("A"),
                    List.of(SelectableOptionCodeDto.builder().code("A").build(),
                            SelectableOptionCodeDto.builder().code("Z").build())));

    assertEquals("Portfolio Model is not buildable on the selected date "+dtf.format(LocalDate.now())+
            ". Please contact your key account manager", rt.getMessage());
  }


  @Test
  void applyAlternativesTest() {
    var options = List.of(SelectableOptionCodeDto.builder().code("A").build(),
            SelectableOptionCodeDto.builder().code("B").build());
    ccsSessionService.applyAlternatives(Set.of("A", "B"),
            SessionAlternative.builder()
                    .addedComponents(List.of(SelectableOptionCodeDto.builder().code("B").build()))
                    .removedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build()))
                    .build(), "Model",
                    "Market", LocalDate.now(), LocalDate.now(),options
                    );

    var selectedList = options.stream().filter(SelectableOptionCodeDto::getSelected).toList();
    var unselectedList = options.stream().filter(code -> !code.getSelected()).toList();
    assertEquals(2, options.size());
    assertEquals(1, selectedList.size());
    assertEquals(1, unselectedList.size());
    assertEquals("B", selectedList.get(0).getCode());
    assertEquals("A", unselectedList.get(0).getCode());
  }

  @Test
  void getAlternativesTest() {
    var dto = mockVehicleConfigDto();
    dto.setVehicleComponents(List.of(SelectableOptionCodeDto
            .builder().code("A").hidden(true).build(), SelectableOptionCodeDto
            .builder().code("Z").hidden(true).build()));
    when(ccsService.getAlternatives(anyString(), anyString(), anyString(), anyString(), anyString(), any()))
            .thenReturn(List.of(SessionAlternative.builder()
                    .removedComponents(List.of(SelectableOptionCodeDto.builder().code("B").build()))
                    .addedComponents(List.of())
                    .build()));

    SessionAlternatives result = ccsSessionService.getAlternatives("model","configId",
            LocalDate.now(), LocalDate.now(), "Market",
            SessionChangeOptions.builder()
                    .options(List.of(SessionChangeOption.builder()
                            .type(SessionOptionType.ADDED)
                            .changedComponent(SessionComponent.builder().code("A").codeType("0").build()).build())).build(),
            Set.of(), Set.of());

    assertEquals("B", result.getAlternatives().get(0).getRemovedComponents().get(0).getCode());
  }

  @Test
  void getAlternativesTest_whenRemovedCodeIsMandatory() {
    var dto = mockVehicleConfigDto();
    when(applicationContextUtil.isExternalApp()).thenReturn(true);
    dto.setVehicleComponents(List.of(SelectableOptionCodeDto
            .builder().code("A").hidden(true).build(), SelectableOptionCodeDto
            .builder().code("Z").hidden(true).build()));
    when(ccsService.getAlternatives(anyString(), anyString(), anyString(), anyString(), anyString(), any()))
            .thenReturn(List.of(SessionAlternative.builder()
                    .removedComponents(List.of(SelectableOptionCodeDto.builder().code("B").build()))
                    .addedComponents(List.of())
                    .build()));

    RuntimeException rt = assertThrows(BuildabilityCheckException.class, () -> ccsSessionService.getAlternatives("model","configId",
            LocalDate.now(), LocalDate.now(), "Market",
            SessionChangeOptions.builder()
                    .options(List.of(SessionChangeOption.builder()
                            .type(SessionOptionType.ADDED)
                            .changedComponent(SessionComponent.builder().code("A").codeType("0").build()).build())).build(),
            Set.of("B"), Set.of()));

    assertEquals("The selected code cannot be applied to the current configuration due to the existing mandatory code(s) B. Please contact your key account manager", rt.getMessage());
  }

  @Test
  void getAlternativesTest_whenAddedCodeIsInvalid() {
    var dto = mockVehicleConfigDto();
    when(applicationContextUtil.isExternalApp()).thenReturn(true);
    dto.setVehicleComponents(List.of(SelectableOptionCodeDto
            .builder().code("A").hidden(true).build(), SelectableOptionCodeDto
            .builder().code("Z").hidden(true).build()));
    when(ccsService.getAlternatives(anyString(), anyString(), anyString(), anyString(), anyString(), any()))
            .thenReturn(List.of(SessionAlternative.builder()
                    .removedComponents(List.of())
                    .addedComponents(List.of(SelectableOptionCodeDto.builder().code("B").build()))
                    .build()));

    RuntimeException rt = assertThrows(BuildabilityCheckException.class, () -> ccsSessionService.getAlternatives("model","configId",
            LocalDate.now(), LocalDate.now(), "Market",
            SessionChangeOptions.builder()
                    .options(List.of(SessionChangeOption.builder()
                            .type(SessionOptionType.ADDED)
                            .changedComponent(SessionComponent.builder().code("A").codeType("0").build()).build())).build(),
            Set.of(), Set.of("B")));

    assertEquals("The selected code cannot be applied to the current configuration due to existing invalid code(s). Please contact your key account manager", rt.getMessage());
  }

  private VehicleConfigDto mockVehicleConfigDto(){
    VehicleConfigDto mockVehicleConfigDto = new VehicleConfigDto();
    mockVehicleConfigDto.setHealingInformation(HealingInformationDto.builder()
            .addedComponents(List.of(HealingComponentDto.builder().name("Code A").code("A").build()))
            .removedComponents(List.of(HealingComponentDto.builder().name("Code Z").code("Z").build()))
            .build());
    mockVehicleConfigDto.setVehicleComponents(List.of(SelectableOptionCodeDto
            .builder().code("M").hidden(true).build()));
    return mockVehicleConfigDto;
  }

  private Brand brandMock(){
    return Brand.builder().organization(Organization.builder()
            .organizationLevel(OrganizationLevel.DE).build()).build();
  }
}
