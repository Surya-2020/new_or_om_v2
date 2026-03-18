package com.mercedesbenz.om.common.brand;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import com.mercedesbenz.om.common.enumeration.BrandName;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mercedesbenz.om.common.repository.BrandRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BrandPropertyTest {
  @Mock
  private BrandRepository brandRepository;

  @InjectMocks
  private BrandProperty brandProperty;

  @Test
  void should_getTransferPath() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.KABE.getName())
            .transferPath(TransferPath.VAN_BDI)
            .build();
    // when
    TransferPath result = brandProperty.getTransferPathFor(brand);
    // then
    assertEquals(TransferPath.VAN_BDI, result);
  }

  @Test
  void should_getTransferPathForBrandName() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.KABE.getName())
            .transferPath(TransferPath.VAN_BDI)
            .build();
    when(brandRepository.findByName(BrandName.KABE.getName()))
            .thenReturn(Optional.of(brand));

    // when
    Optional<TransferPath> result = brandProperty
        .getTransferPathFor(BrandName.KABE.getName());

    // then
    assertTrue(result.isPresent());
    assertEquals(TransferPath.VAN_BDI, result.get());
  }

  @Test
  void should_notGetTransferPathForBrandName() {
    // given
    when(brandRepository.findByName(BrandName.GLOBAL.getName()))
            .thenReturn(Optional.empty());

    // when
    Optional<TransferPath> result = brandProperty
        .getTransferPathFor(BrandName.GLOBAL.getName());

    // then
    assertTrue(result.isEmpty());
  }


  @Test
  void should_logProperties() {
    // given
    Brand brand1 = Brand.builder()
            .name(BrandName.KABE.getName())
            .transferPath(TransferPath.VAN_BDI)
            .build();
    Brand brand2 = Brand.builder()
            .name(BrandName.SIXT.getName())
            .transferPath(TransferPath.RPA)
            .build();
    when(brandRepository.findAll()).thenReturn(List.of(brand1, brand2));

    // when
    brandProperty.logProperties();

    // then
    verify(brandRepository).findAll();
  }

  @Test
  void should_checkIsVanBdiTransferBrand() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.KABE.getName())
            .transferPath(TransferPath.VAN_BDI)
            .build();

    // when
    boolean result = brandProperty.isVanBdiTransferBrand(brand);

    // then
    assertTrue(result);
  }

  @Test
  void should_checkIsNotVanBdiTransferBrand() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.HYMER.getName())
            .transferPath(TransferPath.RPA)
            .build();

    // when
    boolean result = brandProperty.isVanBdiTransferBrand(brand);

    // then
    assertFalse(result);
  }

  @Test
  void should_getRpaTransferredBrandsNames() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.HYMER.getName())
            .transferPath(TransferPath.RPA)
            .build();
    when(brandRepository.findByTransferPath(TransferPath.RPA))
            .thenReturn(List.of(brand));

    // when
    List<String> result = brandProperty.getRpaTransferredBrandsNames();

    // then
    assertEquals(1, result.size());
    assertEquals(BrandName.HYMER.getName(), result.get(0));
  }

  @Test
  void should_checkIsCesarTransferBrand() {
    // given
    Brand brand = Brand.builder()
            .name(BrandName.GLOBAL.getName())
            .transferPath(TransferPath.CESAR)
            .build();

    // when
    boolean result = brandProperty.isCesarTransferBrand(brand);

    // then
    assertTrue(result);
  }

}
