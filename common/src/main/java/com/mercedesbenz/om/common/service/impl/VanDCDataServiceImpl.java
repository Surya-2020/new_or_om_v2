package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.CANCELLATION_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.CONSUMING_MARKET_507;
import static com.mercedesbenz.om.common.util.OmConstants.CONSUMING_MARKET_509;
import static com.mercedesbenz.om.common.util.OmConstants.VANBDI_MARKETS;
import static java.util.Objects.nonNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mercedesbenz.om.common.dto.vandc.Afab;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.mapper.VanDCDataMapper;
import com.mercedesbenz.om.common.repository.VanDCDataRepository;
import com.mercedesbenz.om.common.service.VanDCDataService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class VanDCDataServiceImpl implements VanDCDataService {

  private static final List<String> ORDERING_MARKET_LIST = Arrays
      .asList("507", "253", "224", "293", "509", "577");
  private static final String IGNORE_EVENT_MSG="VanBdi event messages will be ignored as sent to Afab is not triggered";
  private static final String IGNORE_REPLY_MSG="VanBdi reply messages will be ignored as sent to Afab is not triggered";

  private final VanDCDataRepository repository;

  @Override
  @Transactional
  public List<VanDCDataDto> saveRelevantVanDCReplicationData(List<VanDCDataDto> vanDCDataDtos) {
    var filteredData = filterVanReplicationData(vanDCDataDtos);
    var prebookingOrderList = VanDCDataMapper.INSTANCE.toModel(filteredData);
    /*Customer changes validation*/
    var preBookingcommissionNumbers =  prebookingOrderList.stream()
    													.map(VanDCData::getCommissionNumber)
    													.collect(Collectors.toSet());
    
    var existingPrebookingOrders = repository.findByCommissionBumberInAndValidCustomer(preBookingcommissionNumbers)
								    		.stream()
								    		.collect(Collectors.groupingBy(VanDCData::getCommissionNumber));
    log.info("{} vanDc existing preebookings with same incoming commisison number", existingPrebookingOrders.size());
    
    List<VanDCData> updatedExistingOrdersWithCustomerChange = new ArrayList<>();
    if(!existingPrebookingOrders.isEmpty()) {
    	prebookingOrderList.forEach(preBooking -> {
    		List<VanDCData> existingOrders = existingPrebookingOrders.getOrDefault(preBooking.getCommissionNumber(), new ArrayList<>());
//    		exstingOrders.stream()
//    					 .filter(preBookingOrder ->
//                                 !preBookingOrder.getCustomerNumber().equals(preBooking.getCustomerNumber()) ||
//                                 !preBookingOrder.getBaumuster().equals(preBooking.getBaumuster()))
//    					 .forEach(preBookingOrder -> preBookingOrder.setValidCustomer(false));
    		if(!existingOrders.isEmpty()) {
    			existingOrders.forEach(order -> order.setValidCustomer(false));
    			updatedExistingOrdersWithCustomerChange.addAll(existingOrders);
    		}
    	});
    }   
    log.info("{} vanDc updated preebookings with customer changes are ready to save", updatedExistingOrdersWithCustomerChange.size());
    if(!updatedExistingOrdersWithCustomerChange.isEmpty()) {
    	prebookingOrderList.addAll(updatedExistingOrdersWithCustomerChange);
    }
    
    var deletedPreBookings = getDeletedPrebookings(vanDCDataDtos);
    log.info("{} vanDc replication deleted prebooking size are ready to save", deletedPreBookings.size());
    if(!deletedPreBookings.isEmpty()) {
    	prebookingOrderList.addAll(deletedPreBookings);
    }
    log.info("{} vanDc replication messages are ready to save", prebookingOrderList.size());
    repository.saveAll(prebookingOrderList);
    return filteredData;
  }
  
  
	private List<VanDCData> getDeletedPrebookings(List<VanDCDataDto> vanDCDataDtos) {
		log.info("Entered vanDc replication to update deleted prebbokings");
		var prebookingOrderList = filterVanReplicationDeletedData(vanDCDataDtos);
		log.info("vanDc replication to update deleted data and the count is :: {}", prebookingOrderList.size());
		if (!prebookingOrderList.isEmpty()) {
			var prebookingdeletedData = VanDCDataMapper.INSTANCE.toModel(prebookingOrderList);
			var preBookingcommissionNumbers = prebookingdeletedData.stream()
																	.map(VanDCData::getCommissionNumber)
																	.collect(Collectors.toSet());
			var existingPreBookings = repository.findAllByCommissionBumberInPreBookings(preBookingcommissionNumbers);
			log.info("Existing pre bookings available for deletion count is :: {}", prebookingdeletedData.size());
			
			Map<String, VanDCData> latesRecordMap = existingPreBookings.stream()
													.collect(Collectors.toMap(VanDCData::getCommissionNumber, r->r)); 
			var vandcdto = vanDCDataDtos.stream()
					.filter(preBook -> latesRecordMap.containsKey(preBook.getCommissionNumber()))
					.map(preBook -> {
						VanDCData latestPreBookig = latesRecordMap.get(preBook.getCommissionNumber());
						if(latestPreBookig != null)
						{
							VanDCData newEntry = new VanDCData();
							BeanUtils.copyProperties(latestPreBookig, newEntry);
							newEntry.setId(null);
							newEntry.setAnnulment(CANCELLATION_CODE);
							return newEntry;
						}
						return null;
						
					}).filter(Objects::nonNull)
					.collect(Collectors.toList());
			if(!existingPreBookings.isEmpty()){				
				repository.updatePreBooingWithCancellationCode(preBookingcommissionNumbers,CANCELLATION_CODE);
			}
			return vandcdto;
		}
		return Collections.emptyList();
	}


  @Override
  @Transactional
  public Optional<VanDCDataDto> saveRelevantVanBDIReplicationData(VanDCDataDto replicationData,Order order) {
      VanDCData vanDCData = VanDCDataMapper.INSTANCE.toModel(replicationData);
      log.info("VanBdi replication for commissionNumber={} is ready to save",
          replicationData.getCommissionNumber());
      if(isSentToAfabNotTriggered(order)) {
    	  log.info(IGNORE_EVENT_MSG  + ": {}",vanDCData.getCommissionNumber());
    	  vanDCData.setIgnoreMessage(true);;
      }
      repository.save(vanDCData);
      return Optional.of(replicationData);
  }
  
  

  @Override
  @Transactional
  public Optional<VanDCDataDto> saveRelevantVanBDIResponseData(VanDCDataDto responseData,Order order) {
      log.info("VanBdi response for commissionNumber={} is ready to save",
          responseData.getCommissionNumber());    
      VanDCData vanDCData = VanDCDataMapper.INSTANCE.toModel(responseData);
      if(isSentToAfabNotTriggered(order)) {
    	  log.info(IGNORE_REPLY_MSG  + ": {}",vanDCData.getCommissionNumber());
    	  vanDCData.setIgnoreMessage(true);
      }
      repository.save(vanDCData);    
      return Optional.of(responseData);
  }

  @Override
  public Optional<VanDCDataDto> getFor(String commissionNumber) {
    return repository.findFirstByCommissionNumberOrderByVersionNumberDesc(commissionNumber)
                     .map(VanDCDataMapper.INSTANCE::toDto);
  }

  @Override
  public void deleteEntries() {
    var markets = List.of(CONSUMING_MARKET_507, CONSUMING_MARKET_509);
    var oneMonthBefore = LocalDate.now().minusMonths(1L);
    var fourMonthsBefore = LocalDate.now().minusMonths(4L);
    var countLog = "{} entries were deleted";

    log.info("Deleting Entries Older Than 4 Month For Markets 507 & 509");
    var deleted1 = repository.delete507EntriesOlderThan4Months(markets, fourMonthsBefore);
    log.info(countLog, deleted1);

    log.info("Deleting Entries Older Than 1 Month For Markets 507 & 509");
    var deleted2 = repository.delete507EntriesOlderThanMonth(markets, oneMonthBefore);
    log.info(countLog, deleted2);

    log.info("Deleting Entries Older Than Month For Markets Other Than 507 & 509");
    var deleted3 = repository.deleteOtherEntriesOlderThanMonth(markets, oneMonthBefore);
    log.info(countLog, deleted3);
  }

  private List<VanDCDataDto> filterVanReplicationData(List<VanDCDataDto> vanDCDataDtos) {
    return vanDCDataDtos.stream()
                        .filter(VanDCDataServiceImpl::isOrderingMarketInScope)
                        .toList();
  }

  private static boolean isOrderingMarketInScope(VanDCDataDto f) {
    Afab afab = f.getAfab();
    return Objects.nonNull(afab)
        && Objects.nonNull(afab.getOrderingMarket())
        && (ORDERING_MARKET_LIST.contains(afab.getOrderingMarket()));
  }


	@Override
	public VanDCData save(VanDCData vanDCData) {
		return repository.save(vanDCData);		
}
		  
    private boolean isSentToAfabNotTriggered(Order order) {
	    return order.isOrderMatched() && !order.getCreatedInAfab();
   }
    
    private List<VanDCDataDto> filterVanReplicationDeletedData(List<VanDCDataDto> vanDCDataDtos) {
	    return vanDCDataDtos.stream()
	                        .filter(e -> e.getAfab().getOrderingMarket() == null)
	                        .filter(e -> e.getAfab().getAnnulment() != null  || e.getAfab().getAnnulment().equals(""))
	                        .toList();
	  }


	@Override
	public void updatePreBookingIfDeleted(VanDCDataDto responseData) {
		if(responseData.getAfab() !=null && (responseData.getAfab().getAnnulment() != null  ||  "".equals(responseData.getAfab().getAnnulment()))) {
			log.info("Entered vanBDI replication to update deleted prebboking :: {}", responseData.getCommissionNumber());
			repository.updatePreBooingWithCancellationCode(Set.of(responseData.getCommissionNumber()),CANCELLATION_CODE);
			log.info("Updated");
		}		
	}

    @Override
    public VanDCData findById(Long id) {
        return repository.findById(id).orElse(null);
    }

}
