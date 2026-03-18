package com.mercedesbenz.om.dc.replication;

import static com.mercedesbenz.om.common.util.OmConstants.COLOUR_CODE_TYPE;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.OrderConfigEquipment;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.order.option.OptionPicker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class VanBdiReplicationHelper extends VanDcReplicationHelper {

  private VanBdiReplicationHelper(VanDCDataDto vanDCData) {
    super(vanDCData);
  }

  public static VanBdiReplicationHelper of(VanDCDataDto vanDCData) {
    return new VanBdiReplicationHelper(vanDCData);
  }

  @Override
  public List<String> getOptionCodes() {
    return new ArrayList<>(getOrderConfigEquipments()
        .stream()
        .filter(VanBdiReplicationHelper::isNotColor)
        .map(OrderConfigEquipment::getCode)
        .filter(StringUtils::isNotBlank)
        .toList());
  }

  private static boolean isNotColor(OrderConfigEquipment f) {
    return !OptionPicker.isColor(f.getCodeType());
  }

  @Override
  public String getConsumingMarket() {
    String consumingMarket = mapConsumingMarket(vanDCData.getConsumingMarket());
    log.info("VandBdi replication consuming market={} extraction for commission number={}",
        consumingMarket, getCommissionNumber());
    return consumingMarket;
  }

  @Override
  public Optional<String> getColor() {
    log.info("VandBdi replication color extraction for commission number: {}",
        getCommissionNumber());
    return getOrderConfigEquipments()
        .stream()
        .filter(f -> COLOUR_CODE_TYPE.equals(f.getCodeType()))
        .map(OrderConfigEquipment::getCode)
        .findFirst();
  }
  
  @Override
	public LocalDate getDeliveryPeriod() {
		if (vanDCData.getAfab() != null) {
			return mapToLocalDate(vanDCData.getAfab().getDeliveryPeriodVanbdi());
		} else {
			return null;
		}
	}
  
  @Override
	public LocalDate getFactoryDeliveryStartDate() {
		if (vanDCData.getAfab() != null) {
			return mapToLocalDate(vanDCData.getAfab().getFactoryDeliveryStartDateVanbdi());
		} else {
			return null;
		}
	}
  
  @Override
	public LocalDate getProductionCompleteDate() {
	  if (vanDCData.getAfab() != null) {
			return mapToLocalDate(vanDCData.getAfab().getProductionCompleteDateVanbdi());
		} else {
			return null;
		}
	}

  @Override
	public String getInvoiceNo() {
		return Optional.ofNullable(vanDCData.getAfab()).map(Afab::getInvoiceNo).orElse(null);
	}
  
  @Override
	public LocalDate getPdi() {		
		return Optional.ofNullable(vanDCData.getAfab()).map(m-> mapToLocalDate(m.getTakeoverDateVanbdi())).orElse(null);
	}

}
