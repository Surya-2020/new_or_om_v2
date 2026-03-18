package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;

import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.BulkOrderMaster;
import com.mercedesbenz.om.common.entity.Country;
import com.mercedesbenz.om.common.entity.MasterData;
import com.mercedesbenz.om.common.entity.Session;
import com.mercedesbenz.om.common.exception.BulkOrderNotExistsException;
import com.mercedesbenz.om.common.repository.BulkOrderDetailsRepository;
import com.mercedesbenz.om.common.repository.BulkOrderMasterRepository;
import com.mercedesbenz.om.common.repository.OrderRepository;
import com.mercedesbenz.om.common.service.impl.BulkOrderServiceImpl;
import com.mercedesbenz.om.common.service.impl.OrderServiceImpl;
import com.mercedesbenz.om.common.util.OmConstants;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BulkOrderServiceTest {

	@Mock
	private BulkOrderMasterRepository bulkOrderMasterRepository;
	@Mock
	private BulkOrderDetailsRepository bulkOrderDetailsRepository;
	@Mock
	private OrderServiceImpl orderService;
	@Mock
	private OrderRepository orderRepository;
	@Mock
	private BuildabilityService buildabilityService;
	@Mock
	private BrandService brandService;
	@Mock
	private SessionService sessionService;
	@Mock
	private MasterDataService masterDataService;
	@Mock
	private CountryService countryService;
	@Mock
	private UserNotificationService userNotificationService;
	@Mock
	private PriceProtectionService priceProtectionService;
	@Mock
	 private NotificationSettingService notificationSettingService;
	@Mock
	private AutomatedOrderTransmissionService automatedOrderTransmissionService;

  	@InjectMocks
  	private BulkOrderServiceImpl bulkOrderService;

  @Test
  void should_getUploadStatus() {
	  var master = BulkOrderMaster.builder().brand(Brand.builder().id(2l).build()).isActive(true).id(1L).build();
	  master.setCreatedDate(ZonedDateTime.now());
	  var bulkDetails=mockBulkOrderDetails();
    when(bulkOrderMasterRepository.findByBrandIdAndIsActiveTrue(anyLong())).thenReturn(Optional.of(master));
	when(bulkOrderDetailsRepository.findByBulkOrderMasterIdAndActiveTrue(any())).thenReturn(bulkDetails);
    var result = bulkOrderService.getUploadStatus(master.getBrand().getId());
    assertEquals(1, result.getBulkOrderDetailsDto().size());
	assertEquals("ABC, CDE",result.getBulkOrderDetailsDto().get(0).getCodeString());
	assertEquals("nst",result.getBulkOrderDetailsDto().get(0).getNst());
	assertEquals("baum",result.getBulkOrderDetailsDto().get(0).getBaumuster());
	assertEquals(123L,result.getBulkOrderDetailsDto().get(0).getPortfolioId());
	assertEquals(OmConstants.DATE_FORMATTER.format(LocalDate.now()),result.getBulkOrderDetailsDto().get(0).getRequestedDeliveryDate());
  }



	//@Test
	void should_deleteDetails() {
		var result = bulkOrderService.deleteDetail(10L);
		//verify(bulkOrderDetailsRepository,times(1)). (10L);
		assertEquals(10L, result.getId());
	}

	//@Test
	void should_getBulkDetailsByMasterId() {
	  when(bulkOrderDetailsRepository.findByBulkOrderMasterId(anyLong())).thenReturn(mockBulkOrderDetails());
	  var result = bulkOrderService.getBulkOrderDetailsByMasterId(10L);
		assertEquals(1, result.size());
		assertEquals(List.of("ABC", "CDE"),result.get(0).getCodes());
		assertEquals("080",result.get(0).getCountry().getCountryCode());
		assertEquals(LocalDate.now(),result.get(0).getRequestedDeliveryDate());
	}

	@Test
	void should_getBulkOrderMasterFromBrandId() {
		when(bulkOrderMasterRepository.getBulkOrderMasterFromBrandId(anyLong())).thenReturn(BulkOrderMaster.builder().id(18L).build());
		var result = bulkOrderService.getBulkOrderMasterFromBrandId(18L);
		assertEquals(18, result.getId());
	}

	//@Test
	void should_deleteDetailsMaster() {
	//Long result = bulkOrderService.disableBulkOrderMasterFromBrandId(10L);
//		verify(bulkOrderDetailsRepository,times(1)).deleteAllBulkOrderDetailsByMasterId(10L);
//		verify(bulkOrderMasterRepository,times(1)).deleteBulkOrderMaster(10L);
	//	assertEquals(10, result);
	}

////	@Test
//	void should_deleteBulkOrderMasterFromBrandId() {
//	  when(bulkOrderMasterRepository.findByBrandId(anyLong()))
//			  .thenReturn(Optional.ofNullable(BulkOrderMaster.builder().id(10L).build()));
//
//		var result = bulkOrderService.deleteBulkOrderMasterFromBrandId(10L);
//		verify(bulkOrderDetailsRepository,times(1)).deleteAllBulkOrderDetailsByMasterId(10L);
//		verify(bulkOrderMasterRepository,times(1)).deleteBulkOrderMaster(10L);
//		assertEquals(10, result);
//	}

//	@Test
//	void should_deleteBulkOrderMasterFromBrandId_whenSessionMissing() {
//		Exception exception = assertThrows(BulkOrderNotExistsException.class, () ->{
//			bulkOrderService.deleteBulkOrderMasterFromBrandId(90L);
//		});
//		assertEquals("No valid bulk order session found", exception.getMessage());
//	}


	@Test
	void should_updateConfigurationId() {
		when(bulkOrderDetailsRepository.findById(anyLong())).thenReturn(Optional.of(mockBulkOrderDetails().get(0)));
		when(sessionService.updateConfigurationId(anyLong(), any())).thenReturn(2L);
		var result = bulkOrderService.updateConfigurationId(mockBulkOrderDetails().get(0), SessionAlternative.builder().build());
		assertEquals(2L, result);
	}

	@Test
	void should_updateConfigurationId_whenEntityMissing() {
		var result = bulkOrderService.updateConfigurationId(mockBulkOrderDetails().get(0), SessionAlternative.builder().build());
		assertEquals(0L, result);
	}

	@Test
	void should_checkBuildability() {
		when(bulkOrderDetailsRepository.findById(anyLong())).thenReturn(Optional.of(mockBulkOrderDetails().get(0)));
		when(sessionService.buildabilityCheck(anyLong(), any())).thenReturn(SessionAlternatives.builder()
				.alternatives(List.of(SessionAlternative.builder()
						.addedComponents(List.of(SelectableOptionCodeDto.builder().code("A").build())).build())).build());
		var result = bulkOrderService.buildabilityCheck(10L);
		assertEquals(1, result.getAlternatives().get(0).getAddedComponents().size());
	}

	@Test
	void should_retrieve() {
		when(bulkOrderDetailsRepository.findById(10L)).thenReturn(Optional.of(mockBulkOrderDetails().get(0)));
		var result = bulkOrderService.retrieve(10L);
		assertEquals(2L, result);
	}

	@Test
	void should_checkBuildability_whenEntityMissing() {
		var result = bulkOrderService.buildabilityCheck(10L);
        assertNull(result);
	}

	@Test
	void should_retrieve_whenEntityMissing() {
		var result = bulkOrderService.retrieve(10L);
		assertEquals(null, result);
	}

	@Test
	void shouldParseExcel() throws IOException {
	  	when(bulkOrderMasterRepository.save(any())).thenReturn(BulkOrderMaster.builder().id(2L).build());
		when(brandService.findById(9)).thenReturn(Brand.builder().id(9L).build());
		when(countryService.findAllCountryCode()).thenReturn(List.of("080","537"));
		when(masterDataService.findByPortfolioIdAndBrandIdAndActiveAndType(anyLong(), anyLong(), anyBoolean(), anyInt()))
				.thenReturn(MasterData.builder().active(true).forceHidden(false).hidden(false).build());

	  	var result = bulkOrderService.processExcel(getExcelOrder(), 9L, "DE","TEST");
		assertEquals(2L, result);
	}

	private List<BulkOrderDetails> mockBulkOrderDetails() {
		return List.of(BulkOrderDetails.builder().masterData(MasterData.builder().id(123L)
						.portfolioId(123L).baumuster("baum").nst("nst").build())
				.requestedDeliveryDate(LocalDate.now())
						.bulkOrderMaster(BulkOrderMaster.builder().language("DE").build())
				.country(Country.builder().countryCode("080").build())
				.codes(List.of("ABC", "CDE"))
						.session(Session.builder().id(2L).build())
						.isActive(true)
				.build());
	}

	private MockMultipartFile getExcelOrder() throws IOException {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Sheet1");
		Row header = sheet.createRow(1);
		header.createCell(0).setCellValue(1000);
		header.createCell(3).setCellValue(9147);
		header.createCell(4).setCellValue("055,502");
		header.createCell(5).setCellValue("22.11.2025");
		header.createCell(6).setCellValue("080");
		header.createCell(7).setCellValue(10);
		header.createCell(8).setCellValue("Comment");
		header.createCell(9).setCellValue("ABC100");
		header.createCell(10).setCellValue(10);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		workbook.write(out);
		workbook.close();
        return new MockMultipartFile(
                "file", "test.xlsx", "application", out.toByteArray()
        );
	}
}
