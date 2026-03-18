package com.mercedesbenz.om.common.dto.rpa;

import static org.junit.jupiter.api.Assertions.*;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class OfferDtoTest {

    @Test
    void should_getPatternWhenPackageNumbersAreEmpty() {
        // given
        OfferDto build = OfferDto.builder().offerNumber("123").offerDate("2000-01-31").build();
        // when
        String result = build.getPattern();
        // then
        assertEquals("A 123 31.01.00", result);
    }

    @Test
    void should_getPatternWhenPackageNumbersExist() {
        // given
        OfferDto build =
                OfferDto.builder()
                        .offerNumber("123")
                        .offerDate("2000-01-31")
                        .packageNumbers(List.of("11", "2344", "sef"))
                        .build();
        // when
        String result = build.getPattern();
        // then
        assertEquals("A 123/11/2344/sef 31.01.00", result);
    }

    @Test
    void should_addPackageNumbers() {
        // given
        OfferDto offerDto =
                OfferDto.builder().packageNumbers(new ArrayList<>(List.of("1"))).build();
        // when
        offerDto.addPackageNumbers(List.of("2", "3"));
        // then
        Assertions.assertThat(offerDto.getPackageNumbers())
                .hasSize(3)
                .containsExactly("1", "2", "3");
    }

    @Test
    void should_addPackageNumbers_whenPackageNumberDoesNotExistsInOfferDTO() {
        // given
        OfferDto offerDto = OfferDto.builder().build();
        // when
        offerDto.addPackageNumbers(List.of("1", "2"));
        // then
        Assertions.assertThat(offerDto.getPackageNumbers())
                .hasSize(2)
                .containsExactly("1", "2");
    }
}
