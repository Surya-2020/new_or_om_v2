package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.BUSINESS_PROCESS_ID_VALUE;
import static com.mercedesbenz.om.common.util.OmConstants.DOC_TYPE;
import static com.mercedesbenz.om.common.util.OmConstants.GERMANY_ISO_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.GERMAN_LOCALE;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_CONFIRMATION;
import static com.mercedesbenz.om.common.util.OmConstants.OR_SYSTEM_ID;
import static com.mercedesbenz.om.common.util.OmConstants.PAYLOAD_VERSION;
import static com.mercedesbenz.om.common.util.OmConstants.PDF_EXTENSION;
import static com.mercedesbenz.om.common.util.OmConstants.PERCENTAGE_SEVEN_D;
import static java.lang.String.format;
import static java.util.Objects.nonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;

import com.mercedesbenz.om.common.dto.RequestDto;
import com.mercedesbenz.om.common.dto.cusmes.AddressData;
import com.mercedesbenz.om.common.dto.cusmes.AddressDataDirection;
import com.mercedesbenz.om.common.dto.cusmes.AddressDataUsage;
import com.mercedesbenz.om.common.dto.cusmes.AttachmentProvided;
import com.mercedesbenz.om.common.dto.cusmes.BaseMessageData;
import com.mercedesbenz.om.common.dto.cusmes.ChannelEnumAll;
import com.mercedesbenz.om.common.dto.cusmes.LocalizationData;
import com.mercedesbenz.om.common.dto.cusmes.MessageControlParameters;
import com.mercedesbenz.om.common.dto.cusmes.MessagePayload;
import com.mercedesbenz.om.common.dto.cusmes.MessageRequestEnvelope;
import com.mercedesbenz.om.common.dto.cusmes.MessageTypeData;
import com.mercedesbenz.om.common.dto.cusmes.OrderPayload;
import com.mercedesbenz.om.common.dto.cusmes.PayloadData;
import com.mercedesbenz.om.common.dto.cusmes.PayloadType;
import com.mercedesbenz.om.common.dto.cusmes.SingleMessageData;
import com.mercedesbenz.om.common.dto.cusmes.SingleMessageMetaData;
import com.mercedesbenz.om.common.dto.delas.DocumentKeyDto;
import com.mercedesbenz.om.common.dto.delas.OrderConfirmationRequestDTO;
import com.mercedesbenz.om.common.entity.OrderConfirmationRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RequestPayloadUtils {

	public static OrderConfirmationRequestDTO getRequestForDelas(String commissionNumber, String techUser, String plantId) {
		return OrderConfirmationRequestDTO.builder().user(techUser)
				.documentKeyList(getDocumentList(commissionNumber,plantId))
				.build();
	}

	
	public static OrderConfirmationRequestDTO buildDelasRequestPayload(OrderConfirmationRequest request, String techUser, String plantId) {
		return OrderConfirmationRequestDTO.builder().user(techUser)
				.documentKeyList(List.of(DocumentKeyDto.builder().orderNumber(request.getCommissionNumber())
						.documentNumber(format(PERCENTAGE_SEVEN_D, 0)).documentType(DOC_TYPE).factory(getFactoryId(plantId,request.getCommissionNumber())).build()))
				.build();

	}
	
	private static Map<String, String> getFactoryIdFromMap() {
		Map<String, String> map=new HashMap<>();	
		map.put("0650", "0650");
		map.put("1570", "0150");
		map.put("0372", "0420");
		map.put("3980", "0970");
		return map;
	}
	
	private static String getFactoryId(String plantId, String commissionNumber) {
		log.info("Commission Number : {}  PlantId {}",commissionNumber, plantId);
		return getFactoryIdFromMap().get(plantId);
	}


	private static List<DocumentKeyDto> getDocumentList(String commissionNumber, String plantId) {
		return List.of(DocumentKeyDto.builder().orderNumber(commissionNumber).documentNumber(format(PERCENTAGE_SEVEN_D, 0))
						.documentType(DOC_TYPE).factory(getFactoryId(plantId, commissionNumber)).build());	
	}

	public static MessageRequestEnvelope getRequestForCusmes(RequestDto request) {
		return MessageRequestEnvelope.builder().baseMessageData(getBaseMessageData(request))
				.singleMessageDataList(getSingleMessageData(request)).build();

	}

	private static BaseMessageData getBaseMessageData(RequestDto request) {
		return BaseMessageData.builder().listOfOutputChannels(List.of(ChannelEnumAll.EMAIL))
				.localization(LocalizationData.builder().language(getLanguage()).market(GERMANY_ISO_CODE).build())
				.messageType(MessageTypeData.builder().businessProcessId(BUSINESS_PROCESS_ID_VALUE)
						.messageTypeId(ORDER_CONFIRMATION).callingProcessId(OR_SYSTEM_ID).payloadVersion(PAYLOAD_VERSION).build())
				.basePayload(
						PayloadData.builder().data(MessagePayload.builder().build()).type(PayloadType.OBJECT).build())
				.attachmentsProvided(getAttachments(request))
				.messageControlParameters(MessageControlParameters.builder().cleanChannelsByAddress(true).suppressNotify(true)
						.cleanChannelsByTemplateExistence(true).forceNotify(true).noReply(true)
						.removeBlockedAddresses(true).seqBestEffortSending(true).stopAfterFirstSentChannel(true)
						.build())
				.build();

	}

	private static List<AttachmentProvided> getAttachments(RequestDto request) {
		List<AttachmentProvided> attachments=new ArrayList<>();
		request.getPdfDoc().forEach(doc-> {
			AttachmentProvided attachment=new AttachmentProvided();
			attachment.setFilename(doc.getCommissionNumber() +PDF_EXTENSION);
			attachment.setMimeType(MediaType.APPLICATION_PDF_VALUE);
			attachment.setPayload(doc.getPdfString());
			attachments.add(attachment);
		});
		return attachments;
	}

	private static String getLanguage() {		
		return GERMAN_LOCALE;
	}

	private static List<SingleMessageData> getSingleMessageData(RequestDto request) {	
		return List.of(SingleMessageData.builder().metaData(SingleMessageMetaData.builder().customerId(UUID.randomUUID().toString()).elementId(UUID.randomUUID().toString()).build())
				.addressData(getAddressData(request))
				.payload(getPayload(request))
				.build());
	}

	private static PayloadData getPayload(RequestDto request) {
		return PayloadData.builder()
				.data(MessagePayload.builder()
						.brandName(request.getBrandName())
						.order(getOrderInfo(request))		
						.build())
				.type(PayloadType.OBJECT).build();
	}

	private static List<OrderPayload> getOrderInfo(RequestDto request) {
		var orderInfo=new ArrayList<OrderPayload>();
		request.getPdfDoc().stream().forEach(req -> {
			orderInfo.add(OrderPayload.builder()
					.commissionNumber(req.getCommissionNumber())
					.orderReference(req.getExternalOrderId())
					.build());
		});
		return orderInfo;
	}

	private static List<AddressData> getAddressData(RequestDto request) {
		List<AddressData> address=new ArrayList<>();
		if(nonNull(request.getEmail()) && nonNull(request.getEmail().getTo())){
			Arrays.stream(request.getEmail().getTo().split(OmConstants.COMMA)).forEach(toMail->{
				AddressData addressData=AddressData.builder().channel(ChannelEnumAll.EMAIL).direction(AddressDataDirection.DEST ).usage(AddressDataUsage.TO).value(toMail).build();
				address.add(addressData);
			});
		}
		
		return address;
	}

}
