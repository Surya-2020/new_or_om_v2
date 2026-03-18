package com.mercedesbenz.om.external.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import com.mercedesbenz.om.common.dto.ccsconfiguration.OnlineCode;
import com.mercedesbenz.om.common.dto.session.OnlineCodeRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.fge.jsonpatch.JsonPatch;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.WeightDto;
import com.mercedesbenz.om.common.dto.request.LineItems;
import com.mercedesbenz.om.common.dto.session.SessionRequest;
import com.mercedesbenz.om.common.security.helper.AuthorityHelper;
import com.mercedesbenz.om.common.service.SessionService;
import com.mercedesbenz.om.common.util.OmConstants;
import com.mercedesbenz.om.external.common.AbstractControllerTest;
import com.mercedesbenz.om.external.config.MockData;
import com.mercedesbenz.om.external.config.MockedDataSource;
import com.mercedesbenz.om.external.contoller.SessionController;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
class SessionControllerTest extends AbstractControllerTest {

	@Autowired
	private MockData mockData;

	@Mock
	private SessionService sessionService;
	@Mock
	private AuthorityHelper authorityHelper;

	private static final String URL = "/api/configurator/v1/";
	private static final long BRAND_ID = 1l;
	private static final long MASTER_DATA_ID = 2L;
	private static final long SESSION_ID = 4020l;
	private static final long WEIGHT = 20l;
	private static final Long PATCH_ID = 12L;
	private static final long CONFIG_ID = 3L;
	private static final long OPTION_ID = 5L;
	private static final String CODE_2 = "test-code2";
	private static final String CODE_1 = "test-code1";
	private static final Double DISCOUNT_BASE_VEHICLE = 100.0d;
	private static ObjectMapper objectMapper;

	@Override
	public Object getController() {
		return new SessionController(sessionService, authorityHelper);
	}

	@BeforeAll
	static void setUp() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
	}

	@Test
	void testSuccessInitCall() throws Exception {
		SessionRequest request = new SessionRequest();
		request.setBaumuster("90763523");
		request.setLanguage("en");
		request.setMasterDataId(520l);
		when(sessionService.init(BRAND_ID, request)).thenReturn(SESSION_ID);
		mockMvc.perform(post(URL + "init").param("brandId", String.valueOf(BRAND_ID))
				.characterEncoding(OmConstants.UTF8).content(objectMapper.writeValueAsString(request))
				.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk()).andExpect(jsonPath("$").value(SESSION_ID));

	}

	@Test
	void testSuccessRetrieve() throws Exception {
		var sessionView = mockData.getSessionView();
		when(sessionService.retrieve(anyLong(), anyLong(), any(), anyBoolean())).thenReturn(sessionView);
		mockMvc.perform(get(URL + SESSION_ID).param("id", String.valueOf(BRAND_ID))
				.param("masterDataId", String.valueOf(MASTER_DATA_ID)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$.baumuster").value(sessionView.getBaumuster()))
				.andExpect(jsonPath("$.configurationDate").value(sessionView.getConfigurationDate()));
	}

	@Test
	void testBuildabilityCheck() throws Exception {
		var alternatives = mockData.getSessionAlternatives();
		when(sessionService.buildabilityCheck(anyLong(), any())).thenReturn(alternatives);
		mockMvc.perform(get(URL + SESSION_ID + "/buildability-check").param("buildabilityDate", LocalDate.now().toString()).accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.alternatives[0].addedComponents[0].code").value(CODE_2))
				.andExpect(jsonPath("$.alternatives[0].removedComponents[0].code").value(CODE_1));

	}

	@Test
	void testUpdateWeight() throws Exception {
		var weightDto = new WeightDto();
		weightDto.setAmount(200d);
		weightDto.setUnit("2");
		when(sessionService.updateWeight(SESSION_ID, weightDto)).thenReturn(WEIGHT);
		mockMvc.perform(put(URL + SESSION_ID + "/configuration/weight").characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(weightDto)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$").value(WEIGHT));

	}

	@Test
	void testPatch() throws Exception {
		String patchJson = " [{ \"op\": \"replace\", \"path\": \"/deltaWeight/amount\", \"value\": 123321 }]";
		when(sessionService.patch(anyLong(), any(String.class))).thenReturn(PATCH_ID);
		mockMvc.perform(patch(URL + SESSION_ID).characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(patchJson)).contentType("application/json-patch+json")
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$").value(PATCH_ID));
	}

	@Test
	void testSavePortfolio() throws Exception {
		var masterData = mockData.getMasterData();
		when(sessionService.savePortfolio(anyLong(), anyLong(), any())).thenReturn(masterData);
		mockMvc.perform(put(URL + SESSION_ID + "/save").param("masterDataId", String.valueOf(MASTER_DATA_ID))
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$.discountBaseVehicle").value(DISCOUNT_BASE_VEHICLE));
	}

	@Test
	void testCreatePortfolio() throws Exception {
		var masterData = mockData.getMasterData();
		when(sessionService.createTemplate(anyLong(), anyLong(), anyString())).thenReturn(masterData);
		mockMvc.perform(post(URL + SESSION_ID + "/template").param("sessionId", String.valueOf(SESSION_ID))
				.param("templateName", "test").accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$.discountBaseVehicle").value(DISCOUNT_BASE_VEHICLE));

	}

	@Test
	void testUpdateConfigId() throws Exception {
		var alternative = mockData.getSessionAlternatives().getAlternatives().get(0);
		when(sessionService.updateConfigurationId(anyLong(), any())).thenReturn(CONFIG_ID);
		mockMvc.perform(put(URL + SESSION_ID + "/configuration").characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(alternative)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$").value(CONFIG_ID));

	}

	@Test
	void testOption() throws Exception {
		SelectableOptionCodeDto option = new SelectableOptionCodeDto();
		option.setCode("test");
		option.setCodeType("T");
		option.setName("test-code");
		when(sessionService.option(anyLong(), any())).thenReturn(OPTION_ID);
		mockMvc.perform(put(URL + SESSION_ID + "/option").characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(option)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$").value(OPTION_ID));
	}

	@Test
	void testAlternatives() throws Exception {
		var alternatives = mockData.getSessionAlternatives();
		when(sessionService.alternatives(anyLong(), any())).thenReturn(alternatives);
		mockMvc.perform(put(URL + SESSION_ID).characterEncoding(OmConstants.UTF8)
				.content(objectMapper.writeValueAsString(alternatives)).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON_VALUE)).andExpect(status().isOk())
				.andExpect(jsonPath("$.alternatives[0].addedComponents[0].code").value(CODE_2))
				.andExpect(jsonPath("$.alternatives[0].removedComponents[0].code").value(CODE_1));

	}

	@Test
	void retrieveOnlineCode() throws Exception {
		var onlineCode = new OnlineCode();
		onlineCode.setValue("Test");

		OnlineCodeRequest onlineCodeRequest = OnlineCodeRequest.builder()
				.sessionId(10L)
				.build();

		when(sessionService.retrieveOnlineCode(10L)).thenReturn(onlineCode);
		mockMvc.perform(post(URL + "onlineCode").characterEncoding(OmConstants.UTF8)
						.content(objectMapper.writeValueAsString(onlineCodeRequest))
						.contentType(MediaType.APPLICATION_JSON)
						.accept(MediaType.APPLICATION_JSON_VALUE))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.onlineCode").value("Test"));

	}
	
}
