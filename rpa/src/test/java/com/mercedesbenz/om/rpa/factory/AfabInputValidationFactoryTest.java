package com.mercedesbenz.om.rpa.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.rpa.AbhOrderCreationDto;
import com.mercedesbenz.om.common.exception.DataValidationException;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.ZonedDateTime;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class AfabInputValidationFactoryTest {

  @Test
  void should_createAbhOrderCreationValidator() {
    // given
    AbhOrderCreationDto abhOrderCreationDto = AbhOrderCreationDto.builder()
                                                                 .build();
    // when
    Consumer<AbhOrderCreationDto> result = AfabInputValidationFactory.createAbhOrderCreationValidator();
    // then
    assertNotNull(result);
    DataValidationException exception = assertThrows(DataValidationException.class,
        () -> result.accept(abhOrderCreationDto));
    String message = exception.getMessage();
    assertTrue(message.contains(OmConstants.PRIME_CONTRACTORSHIP_TYPE));
    assertTrue(message.contains(OmConstants.VEHICLE_BODY_TYPE_KEY));
    assertTrue(message.contains(OmConstants.VEHICLE_BODY_TYPE_NAME));
    assertTrue(message.contains(OmConstants.RELEASE_NUMBER));
    assertTrue(message.contains(OmConstants.RELEASE_DATE));
    assertTrue(message.contains(OmConstants.MODDING_CENTER_OF_GR));
    assertTrue(message.contains(OmConstants.ABH_NAME));
    assertTrue(message.contains(OmConstants.PARTNER_STATUS));
    assertTrue(message.contains(OmConstants.ABH_NUMBER));
    assertTrue(message.contains(OmConstants.PROCESS_ID));
    assertTrue(message.contains(OmConstants.MODDING_TIME));
    assertTrue(message.contains(OmConstants.SUBJECT));
    assertTrue(message.contains(OmConstants.OFFER_DATE));
    assertTrue(message.contains(OmConstants.WARRANTY_TR));
  }

  @Test
  void should_createAbhOrderCreationValidator111() {
    // given
    AbhOrderCreationDto abhOrderCreationDto = mock(AbhOrderCreationDto.class);
    when(abhOrderCreationDto.getPrimeContractorShipType()).thenReturn("primeContractorShipType");
    when(abhOrderCreationDto.getVehicleBodyTypeKey()).thenReturn("vehicleBodyTypeKey");
    when(abhOrderCreationDto.getVehicleBodyTypeName()).thenReturn("vehicleBodyTypeName");
    when(abhOrderCreationDto.getReleaseNumber()).thenReturn("releaseNumber");
    when(abhOrderCreationDto.getAbhName()).thenReturn("abhName");
    when(abhOrderCreationDto.getPartnerStatus()).thenReturn("partnerStatus");
    when(abhOrderCreationDto.getAbhNumber()).thenReturn("abhNumber");
    when(abhOrderCreationDto.getProcessId()).thenReturn("processId");
    when(abhOrderCreationDto.getSubject()).thenReturn("subject");
    when(abhOrderCreationDto.getReleaseDate()).thenReturn(ZonedDateTime.now());
    when(abhOrderCreationDto.getModdingCenterOfGravity()).thenReturn(1);
    when(abhOrderCreationDto.getModdingTime()).thenReturn(7);
    when(abhOrderCreationDto.getOfferDate()).thenReturn(ZonedDateTime.now());
    when(abhOrderCreationDto.getWarranty()).thenReturn(5);

    // when
    Consumer<AbhOrderCreationDto> result = AfabInputValidationFactory.createAbhOrderCreationValidator();
    result.accept(abhOrderCreationDto);
    // then
    assertNotNull(result);
    verify(abhOrderCreationDto).getPrimeContractorShipType();
    verify(abhOrderCreationDto).getVehicleBodyTypeKey();
    verify(abhOrderCreationDto).getVehicleBodyTypeName();
    verify(abhOrderCreationDto).getReleaseNumber();
    verify(abhOrderCreationDto).getAbhName();
    verify(abhOrderCreationDto).getPartnerStatus();
    verify(abhOrderCreationDto).getAbhNumber();
    verify(abhOrderCreationDto).getProcessId();
    verify(abhOrderCreationDto).getSubject();
    verify(abhOrderCreationDto).getReleaseDate();
    verify(abhOrderCreationDto).getModdingCenterOfGravity();
    verify(abhOrderCreationDto).getModdingTime();
    verify(abhOrderCreationDto).getOfferDate();
    verify(abhOrderCreationDto).getWarranty();
  }
}
