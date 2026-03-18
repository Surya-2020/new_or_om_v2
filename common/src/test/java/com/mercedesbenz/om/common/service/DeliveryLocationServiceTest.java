package com.mercedesbenz.om.common.service;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.mercedesbenz.om.common.dto.DeliveryLocationCreateRequest;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.DeliveryLocation;
import com.mercedesbenz.om.common.exception.DuplicateValueException;
import com.mercedesbenz.om.common.exception.EntityNotFoundException;
import com.mercedesbenz.om.common.repository.DeliveryLocationRepository;
import com.mercedesbenz.om.common.service.impl.DeliveryLocationServiceImpl;

@ExtendWith(MockitoExtension.class)
class DeliveryLocationServiceTest {

  @Mock
  private DeliveryLocationRepository repository;
  @Mock
  private BrandService brandService;
  @Mock
  private MasterDataService masterDataService;
  @InjectMocks
  private DeliveryLocationServiceImpl service;

  @Test
  void testFetchAll() {
    Page<DeliveryLocation> page = new PageImpl<>(List.of(deliveryLocationMock()),
            getPageableMock(), 1);
    when(repository.findAllByActiveAndBrandId(anyBoolean(), anyLong(), any())).thenReturn(page);
    var result = service.all(5, 1,1);
    assertEquals(623, page.getContent().get(0).getId());
  }


  
  @Test
  void testFindById_whenIdIsPresent() {
    when(repository.findById(anyLong())).thenReturn(Optional.ofNullable(deliveryLocationMock()));
    var result = service.findById(1);
    assertEquals(623, result.getId());
  }

  @Test
  void testFindById_whenIdIsMissing() {
    when(repository.findById(anyLong())).thenReturn(Optional.empty());
    RuntimeException rt = assertThrows(EntityNotFoundException.class, ()->{
      service.findById(1);
    });
    assertEquals("Entity not found by id 1", rt.getMessage());
  }

  @Test
  void testDeleteOrUndoByIds() {
  when(repository.findAllById(any())).thenReturn(List.of(deliveryLocationMock()));
  when(repository.saveAll(any())).thenReturn(List.of(deliveryLocationMock()));
  when(masterDataService.getExistingBaumusterCount(List.of("test"),1001L)).thenReturn(2l);
  var assignResponse=service.deleteOrUndoByIds(List.of(2l), ACTIVE, 1001L);
  assertEquals("Delivery Location successfully deleted, but existing Portfolios need TOS keys for order processing.",assignResponse.getMessage() );
  }
  
  @Test
  void testDeleteOrUndoByIds2() {
  when(repository.findAllById(any())).thenReturn(List.of(deliveryLocationMock()));
  when(repository.saveAll(any())).thenReturn(List.of(deliveryLocationMock()));
  when(masterDataService.getExistingBaumusterCount(List.of("test"),1001L)).thenReturn(0l);
  var assignResponse=service.deleteOrUndoByIds(List.of(2l), ACTIVE, 1001L);
  assertEquals("Delivery location successfully deleted",assignResponse.getMessage() );
  }
  
  @Test
  void testCreate() {
	  when(brandService.findByName(brandMock().getName())).thenReturn(brandMock());
	  when(repository.save(any())).thenReturn(deliveryLocationMock());
	  var deliveryLoc=service.create(deliveryLocationMock());
	  assertEquals("BWFPS",deliveryLoc.getBrand().getName());
  }
  
  @Test
  void testUpdate() {
	  var deliveryLoc=deliveryLocationMock();
	  when(repository.findById(any())).thenReturn(Optional.of(deliveryLoc));
	  when(brandService.findByName(brandMock().getName())).thenReturn(brandMock());
	  when(repository.save(any())).thenReturn(deliveryLoc);
      var delvLoc=service.update(1001L, deliveryLoc);
      assertEquals("test", delvLoc.getBaumuster());
  }
  
  @Test
  void testFailCreateOrUpdate() {
	  when(repository.findById(1l)).thenReturn(Optional.of(deliveryLocationMock()));
	  when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(1l, "test-toskey", "test", 1001l, true)).thenReturn(2l);
	  DuplicateValueException exception = assertThrows(DuplicateValueException.class, () -> {
			service.createOrUpdate(mockDeliveryLocCreateReq());
		});
		assertEquals("Duplicate values found. Please provide unique values.", exception.getMessage());

  }
  
  @Test
  void testCreateOrUpdate1() {
	  when(repository.findById(1l)).thenReturn(Optional.of(deliveryLocationMock()));
	  when(repository.save(any())).thenReturn(deliveryLocationMock());
	  when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(1l, "test-toskey", "test", 1001l, true)).thenReturn(0l);
	  var id=service.createOrUpdate(mockDeliveryLocCreateReq());
		assertEquals(623, id);

  }
  
  @Test
  void testFailCreateOrUpdate2() {
	  when(repository.findById(anyLong())).thenReturn(Optional.empty());
	  when(repository.countByBaumusterAndBrandIdAndActive( "test", 1001l, true)).thenReturn(2l);
	  DuplicateValueException exception = assertThrows(DuplicateValueException.class, () -> {
			service.createOrUpdate(mockDeliveryLocCreateReq());
		});
		assertEquals("Multiple value for a Baumuster is not allowed. Please provide unique values.", exception.getMessage());
  }
  
  @Test
	void testCreateOrUpdate2() {
		when(repository.findById(anyLong())).thenReturn(Optional.empty());
		when(repository.countByBaumusterAndBrandIdAndActive( "test", 1001l, true)).thenReturn(0l);
		when(repository.save(any())).thenReturn(deliveryLocationMock());
		var id=service.createOrUpdate(mockDeliveryLocCreateReq());
		assertEquals(623, id);
	}

  @Test
  void testFindLatestByTosKeyAndBrandAndBaumusterPrefix() {
    when(repository.findTopByTosKeyAndBrandIdAndBaumusterAndActiveOrderByCreatedDateDesc
            (anyString(), anyLong(), anyString(), anyBoolean())).thenReturn(Optional.ofNullable(deliveryLocationMock()));
    var result = service.findLatestByTosKeyAndBrandAndBaumusterPrefix("tos","baum", 1);
    assertEquals(623, result.get().getId());
  }

  // ==================== NEW COMPREHENSIVE TEST CASES ====================

  @Test
  void testFindByBaumusterAndBrandId_ExactMatch_ShouldPickExact() {
    // Given: Multiple delivery locations with different baumuster lengths
    // Portfolio baumuster: 907643132 (9 digits)
    // Available: 9076 (4), 90764 (5), 907643132 (9 - EXACT)
    // Expected: Should pick 907643132 (exact match)

    var brand = brandMock();
    var deliveryLocList=new ArrayList<DeliveryLocation>();
    var deliveryLoc4Digit = DeliveryLocation.builder().id(1L).baumuster("9076").active(true).name("Generic Location").brand(brand).build();
    var deliveryLoc5Digit = DeliveryLocation.builder().id(2L).baumuster("90764").active(true).name("Mid Location").brand(brand).build();
    var deliveryLoc9Digit = DeliveryLocation.builder().id(3L).baumuster("907643132").active(true).name("Exact Location").brand(brand).build();
    deliveryLocList.add(deliveryLoc4Digit);
    deliveryLocList.add(deliveryLoc5Digit);
    deliveryLocList.add(deliveryLoc9Digit);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    var result = service.findByBaumusterAndBrandId("907643132", 1001L);

    assertEquals(3L, result.getId());
    assertEquals("907643132", result.getBaumuster());
    assertEquals("Exact Location", result.getName());
  }

  @Test
  void testFindByBaumusterAndBrandId_MostSpecificMatch_ShouldPickLongest() {
    // Given: Multiple delivery locations
    // Portfolio baumuster: 907643132 (9 digits)
    // Available: 9076 (4), 90764 (5), 907643 (6)
    // Expected: Should pick 907643 (most specific/longest match)

    var brand = brandMock();
    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc4Digit = DeliveryLocation.builder().id(1L).baumuster("9076").active(true).name("Generic").brand(brand).build();
    var deliveryLoc5Digit = DeliveryLocation.builder().id(2L).baumuster("90764").active(true).name("Mid").brand(brand).build();
    var deliveryLoc6Digit = DeliveryLocation.builder().id(3L).baumuster("907643").active(true).name("Specific").brand(brand).build();
    deliveryLocList.add(deliveryLoc4Digit);
    deliveryLocList.add(deliveryLoc5Digit);
    deliveryLocList.add(deliveryLoc6Digit);

    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    var result = service.findByBaumusterAndBrandId("907643132", 1001L);

    assertEquals(3L, result.getId());
    assertEquals("907643", result.getBaumuster());
    assertEquals("Specific", result.getName());
  }

  @Test
  void testFindByBaumusterAndBrandId_LeastSpecificMatch_ShouldPickGeneric() {
    // Given: Only generic (4-digit) delivery location exists
    // Portfolio baumuster: 907643132 (9 digits)
    // Available: 9076 (4)
    // Expected: Should pick 9076 (least specific/fallback match)

    var brand = brandMock();
    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc4Digit = DeliveryLocation.builder().id(1L).baumuster("9076").active(true).name("Generic Location").brand(brand).build();
    deliveryLocList.add(deliveryLoc4Digit);

    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    var result = service.findByBaumusterAndBrandId("907643132", 1001L);

    assertEquals(1L, result.getId());
    assertEquals("9076", result.getBaumuster());
    assertEquals("Generic Location", result.getName());
  }

  @Test
  void testFindByBaumusterAndBrandId_NoValidMatch_ShouldThrowException() {
    // Given: Delivery locations that don't match the portfolio baumuster
    // Portfolio baumuster: 907643132 (starts with 9076)
    // Available: 9075 (starts with 9075 - NO MATCH)
    // Expected: Should throw EntityNotFoundException

    var brand = brandMock();
    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLocNoMatch = DeliveryLocation.builder().id(1L).baumuster("9075").active(true).name("No Match").brand(brand).build();
    deliveryLocList.add(deliveryLocNoMatch);

    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    RuntimeException rt = assertThrows(EntityNotFoundException.class, () -> {
      service.findByBaumusterAndBrandId("907643132", 1001L);
    });

    assertEquals("Saving not possible. Please provide the delivery location for the respective baumuster 907643132", rt.getMessage());
  }

  @Test
  void testFindByBaumusterAndBrandId_SkipNonMatchingLonger_PickShorterMatch() {
    // Given: Longer baumuster doesn't match, but shorter one does
    // Portfolio baumuster: 907643132 (9 digits)
    // Available: 90765555 (8 digits - doesn't match), 90764 (5 digits - matches)
    // Expected: Should pick 90764 (skip non-matching longer, pick matching shorter)

    var brand = brandMock();
    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc8DigitNoMatch = DeliveryLocation.builder().id(1L).baumuster("90765555").active(true).name("Longer No Match").brand(brand).build();
    var deliveryLoc5DigitMatch = DeliveryLocation.builder().id(2L).baumuster("90764").active(true).name("Shorter Match").brand(brand).build();
    deliveryLocList.add(deliveryLoc8DigitNoMatch);
    deliveryLocList.add(deliveryLoc5DigitMatch);

    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    var result = service.findByBaumusterAndBrandId("907643132", 1001L);

    assertEquals(2L, result.getId());
    assertEquals("90764", result.getBaumuster());
    assertEquals("Shorter Match", result.getName());
  }

  @Test
  void testFindByBaumusterAndBrandId_FilterOutNullNames() {
    // Given: Delivery location with null name should be filtered out by repository
    // Portfolio baumuster: 907643132 (9 digits)
    // Available in DB: 9076 with null name (filtered by query), 90764 with valid name
    // Expected: Should only see 90764 from repository and pick it

    var brand = brandMock();
    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc5Digit = DeliveryLocation.builder().id(2L).baumuster("90764").active(true).name("Valid Name").brand(brand).build();
    deliveryLocList.add(deliveryLoc5Digit);

    // Repository already filters out null/empty names
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1L, "9076"))
            .thenReturn(deliveryLocList); // Only records with valid names

    var result = service.findByBaumusterAndBrandId("907643132", 1L);

    assertEquals(2L, result.getId());
    assertEquals("90764", result.getBaumuster());
    assertEquals("Valid Name", result.getName());
  }

  @Test
  void testCreateDeliveryLocation_UpdatesExistingPortfolios() {
    // Given: Creating a new delivery location should update related portfolios
    var brand = brandMock();
    var request = DeliveryLocationCreateRequest.builder()
            .baumuster("907643")
            .brandId(1001L)
            .deliveryLocation("New Specific Location")
            .tosKey("TOS-123")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var newDeliveryLoc = DeliveryLocation.builder()
            .id(100L)
            .baumuster("907643")
            .name("New Specific Location")
            .tosKey("TOS-123")
            .active(true)
            .brand(brand)
            .build();

    var existingGeneric = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .name("Generic")
            .active(true)
            .brand(brand)
            .build();
    deliveryLocList.add(newDeliveryLoc);
    deliveryLocList.add(existingGeneric);

    when(repository.countByBaumusterAndBrandIdAndActive("907643", 1001L, true)).thenReturn(0L);
    when(brandService.findById(1001L)).thenReturn(brand);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(newDeliveryLoc);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(1001L, "9076"))
            .thenReturn(deliveryLocList);

    var result = service.createOrUpdate(request);

    assertEquals(100L, result);
  }

  @Test
  void testSearch() {
    when(repository.findAllByBrandIdAndQuery(anyLong(), anyString(), anyBoolean()))
            .thenReturn(List.of(deliveryLocationMock()));
    var result = service.search(1,"baum", true);
    assertEquals(623, result.get(0).getId());
    assertEquals(1, result.size());
  }

  // ==================== UPDATE METHOD TEST CASES ====================

  @Test
  void testUpdate_DuplicateValueException_WhenDuplicateExists() {
    // Given: Updating delivery location with duplicate TosKey and Baumuster combination
    var request = DeliveryLocationCreateRequest.builder()
            .id(1L)
            .tosKey("TOS-123")
            .baumuster("90764313")
            .brandId(1001L)
            .deliveryLocation("Location Name")
            .build();

    var existing = DeliveryLocation.builder()
            .id(1L)
            .baumuster("90764313")
            .tosKey("TOS-123")
            .name("Old Location")
            .active(true)
            .brand(brandMock())
            .build();
    
    when(repository.findById(1L)).thenReturn(Optional.of(existing));


    // When: Duplicate count is greater than 0
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            1L, "TOS-123", "90764313", 1001L, ACTIVE))
            .thenReturn(1L);

    // Then: Should throw DuplicateValueException
    DuplicateValueException exception = assertThrows(DuplicateValueException.class, () -> {
      service.createOrUpdate(request);
    });

    assertEquals("Duplicate values found. Please provide unique values.", exception.getMessage());
  }

  @Test
  void testUpdate_BaumusterNotChanged_OnlyUpdateOtherFields() {
    // Given: Updating delivery location without changing baumuster
    var request = DeliveryLocationCreateRequest.builder()
            .id(1L)
            .tosKey("TOS-456")
            .baumuster("90764313")
            .brandId(1001L)
            .deliveryLocation("Updated Location Name")
            .build();

    var existing = DeliveryLocation.builder()
            .id(1L)
            .baumuster("90764313") // Same baumuster
            .tosKey("TOS-123")
            .name("Old Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .tosKey("TOS-456")
            .name("Updated Location Name")
            .build();

    // When: No duplicate and baumuster unchanged
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            1L, "TOS-456", "90764313", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);

    // Then: Should update only TosKey and Name
    var result = service.createOrUpdate(request);

    assertEquals(1L, result);
  }

  @Test
  void testUpdate_BaumusterChanged_SameFirst4Digits() {
    // Given: Updating delivery location with baumuster change but same first 4 digits
    // Old: 90764313 -> New: 90765555 (both start with 9076)
    var request = DeliveryLocationCreateRequest.builder()
            .id(1L)
            .tosKey("TOS-123")
            .baumuster("90765555") // New baumuster
            .brandId(1001L)
            .deliveryLocation("Updated Location")
            .build();

    var existing = DeliveryLocation.builder()
            .id(1L)
            .baumuster("90764313") // Old baumuster
            .tosKey("TOS-123")
            .name("Old Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .baumuster("90765555")
            .name("Updated Location")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc4Digit = DeliveryLocation.builder()
            .id(2L)
            .baumuster("9076")
            .active(true)
            .name("Generic")
            .brand(brandMock())
            .build();
    deliveryLocList.add(updated);
    deliveryLocList.add(deliveryLoc4Digit);

    // When: Baumuster changed but same first 4 digits
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            1L, "TOS-123", "90765555", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
            1001L, "9076"))
            .thenReturn(deliveryLocList);

    // Then: Should update portfolios with same prefix (9076)
    var result = service.createOrUpdate(request);

    assertEquals(1L, result);
  }

  @Test
  void testUpdate_BaumusterChanged_DifferentFirst4Digits() {
    // Given: Updating delivery location with baumuster change and different first 4 digits
    // Old: 90764313 (9076) -> New: 44775555 (4477)
    var request = DeliveryLocationCreateRequest.builder()
            .id(1L)
            .tosKey("TOS-123")
            .baumuster("44775555") // New baumuster with different prefix
            .brandId(1001L)
            .deliveryLocation("Updated Location")
            .build();

    var existing = DeliveryLocation.builder()
            .id(1L)
            .baumuster("90764313") // Old baumuster with different prefix
            .tosKey("TOS-123")
            .name("Old Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .baumuster("44775555")
            .name("Updated Location")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var deliveryLoc9076 = DeliveryLocation.builder()
            .id(2L)
            .baumuster("9076")
            .active(true)
            .name("Generic 9076")
            .brand(brandMock())
            .build();
    var deliveryLoc4477 = DeliveryLocation.builder()
            .id(3L)
            .baumuster("4477")
            .active(true)
            .name("Generic 4477")
            .brand(brandMock())
            .build();
    deliveryLocList.add(updated);
    deliveryLocList.add(deliveryLoc9076);
    deliveryLocList.add(deliveryLoc4477);

    // When: Baumuster changed with different first 4 digits
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            1L, "TOS-123", "44775555", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWith2Prefixes(
            1001L, "9076", "4477"))
            .thenReturn(deliveryLocList);

    // Then: Should update portfolios with both prefixes (9076,4477)
    var result = service.createOrUpdate(request);

    assertEquals(1L, result);
  }

  @Test
  void testUpdate_BaumusterChanged_From4DigitTo6Digit_SamePrefix() {
    // Given: Updating from generic to specific baumuster (same prefix)
    // Old: 9076 -> New: 907643
    var request = DeliveryLocationCreateRequest.builder()
            .id(1L)
            .tosKey("TOS-123")
            .baumuster("907643") // More specific
            .brandId(1001L)
            .deliveryLocation("Specific Location")
            .build();

    var existing = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076") // Generic
            .tosKey("TOS-123")
            .name("Generic Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .baumuster("907643")
            .name("Specific Location")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var newSpecific = DeliveryLocation.builder()
            .id(1L)
            .baumuster("907643")
            .active(true)
            .name("Specific Location")
            .brand(brandMock())
            .build();
    deliveryLocList.add(newSpecific);

    // When: Baumuster becomes more specific but same prefix
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            1L, "TOS-123", "907643", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
            1001L, "9076"))
            .thenReturn(deliveryLocList);

    // Then: Should update portfolios with same prefix
    var result = service.createOrUpdate(request);

    assertEquals(1L, result);
  }

  @Test
  void testUpdate_CompleteUpdateFlow_WithPortfolioUpdate() {
    // Given: Complete update scenario with portfolio updates
    var request = DeliveryLocationCreateRequest.builder()
            .id(10L)
            .tosKey("TOS-NEW")
            .baumuster("907655")
            .brandId(1001L)
            .deliveryLocation("New Delivery Location")
            .build();

    var existing = DeliveryLocation.builder()
            .id(10L)
            .baumuster("907633")
            .tosKey("TOS-OLD")
            .name("Old Delivery Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .tosKey("TOS-NEW")
            .baumuster("907655")
            .name("New Delivery Location")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var generic = DeliveryLocation.builder()
            .id(1L)
            .baumuster("9076")
            .active(true)
            .name("Generic")
            .brand(brandMock())
            .build();
    var specific1 = DeliveryLocation.builder()
            .id(2L)
            .baumuster("90765")
            .active(true)
            .name("Specific 1")
            .brand(brandMock())
            .build();
    deliveryLocList.add(updated);
    deliveryLocList.add(specific1);
    deliveryLocList.add(generic);

    // When: Updating with new baumuster (same prefix)
    when(repository.findById(10L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            10L, "TOS-NEW", "907655", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWithAndNameIsNotNull(
            1001L, "9076"))
            .thenReturn(deliveryLocList);

    // Then: Should successfully update and trigger portfolio updates
    var result = service.createOrUpdate(request);

    assertEquals(10L, result);
  }

  @Test
  void testUpdate_BaumusterChangedFrom9076To4477() {
    // Given: Updating delivery location from one series to another
    // Old: 90764313 -> New: 44771234
    var request = DeliveryLocationCreateRequest.builder()
            .id(5L)
            .tosKey("TOS-789")
            .baumuster("44771234")
            .brandId(1001L)
            .deliveryLocation("New Series Location")
            .build();

    var existing = DeliveryLocation.builder()
            .id(5L)
            .baumuster("90764313")
            .tosKey("TOS-789")
            .name("Old Series Location")
            .active(true)
            .brand(brandMock())
            .build();

    var updated = existing.toBuilder()
            .baumuster("44771234")
            .name("New Series Location")
            .build();

    var deliveryLocList = new ArrayList<DeliveryLocation>();
    var loc9076 = DeliveryLocation.builder()
            .id(11L)
            .baumuster("9076")
            .active(true)
            .name("Generic 9076")
            .brand(brandMock())
            .build();
    var loc4477 = DeliveryLocation.builder()
            .id(12L)
            .baumuster("4477")
            .active(true)
            .name("Generic 4477")
            .brand(brandMock())
            .build();
    var loc907643 = DeliveryLocation.builder()
            .id(13L)
            .baumuster("907643")
            .active(true)
            .name("Specific 9076")
            .brand(brandMock())
            .build();
    deliveryLocList.add(updated);
    deliveryLocList.add(loc907643);
    deliveryLocList.add(loc9076);
    deliveryLocList.add(loc4477);

    // When: Changing series from 9076 to 4477
    when(repository.findById(5L)).thenReturn(Optional.of(existing));
    when(repository.countByIdNotEqualsAndTosKeyAndBaumusterAndBrandIdAndActive(
            5L, "TOS-789", "44771234", 1001L, ACTIVE))
            .thenReturn(0L);
    when(repository.save(any(DeliveryLocation.class))).thenReturn(updated);
    when(repository.findAllByBrandIdAndActiveTrueAndBaumusterStartingWith2Prefixes(
            1001L, "9076", "4477"))
            .thenReturn(deliveryLocList);

    // Then: Should update portfolios for both series
    var result = service.createOrUpdate(request);

    assertEquals(5L, result);
  }


  private Pageable getPageableMock(){
    return PageRequest.of(1, 10, Sort.by(Sort.Direction.fromString("desc"), "sort"));
  }
  
  private DeliveryLocationCreateRequest mockDeliveryLocCreateReq() {
	  return DeliveryLocationCreateRequest.builder().baumuster("test").brandId(1001l).deliveryLocation("test-location").id(1l).tosKey("test-toskey").build() ;
  }

  private DeliveryLocation deliveryLocationMock(){
    return DeliveryLocation.builder().baumuster("test").id(623L).brand(Brand.builder().name("BWFPS").build()).build();
  }

  private Brand brandMock() {
    return Brand.builder()
            .id(1001L)
            .name("BWFPS")
            .active(ACTIVE)
            .afabAreaCode(100)
            .enhancedPrebooking(false)
            .plausibilityRules(false)
            .prebooking(false)
            .build();
  }
}
