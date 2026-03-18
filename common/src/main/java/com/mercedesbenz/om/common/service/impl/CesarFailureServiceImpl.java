package com.mercedesbenz.om.common.service.impl;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.common.entity.FailureCesarReplication;
import com.mercedesbenz.om.common.entity.FailureCesarResponse;
import com.mercedesbenz.om.common.repository.CesarReplicationFailureRepository;
import com.mercedesbenz.om.common.repository.CesarResponseFailureRepository;
import com.mercedesbenz.om.common.service.CesarFailureService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CesarFailureServiceImpl implements CesarFailureService {

	private final CesarResponseFailureRepository cesarResponseFailureRepository;
	private final CesarReplicationFailureRepository cesarReplicationFailureRepository;

	@Override
	public void handleCesarReplicationFailure(OrderReplication cesarReplicationData, String message) {
		if (Objects.nonNull(cesarReplicationData) && Objects.nonNull(cesarReplicationData.getOrderInfo())) {
			cesarReplicationFailureRepository.save(FailureCesarReplication.builder()
					.commissionNumber(cesarReplicationData.getOrderInfo().getCommissionNumber())
					.customerOrderNumber(cesarReplicationData.getOrderInfo().getCustomerOrderNumber())
					.description(message)
					.cesarReplicationDto(cesarReplicationData)
					.build());
		}
	}

	@Override
	public void handleCesarResponseFailure(OrderResponse cesarResponseDto, String message) {
		if (Objects.nonNull(cesarResponseDto) && Objects.nonNull(cesarResponseDto.getOrderInfo())) {
			cesarResponseFailureRepository.save(FailureCesarResponse.builder()
					.commissionNumber(cesarResponseDto.getOrderInfo().getCommissionNumber())
					.customerOrderNumber(cesarResponseDto.getOrderInfo().getCustomerOrderNumber())
					.description(message)
					.cesarResponseDto(cesarResponseDto)
					.build());
		}
	}

}
