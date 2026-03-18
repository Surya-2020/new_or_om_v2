package com.mercedesbenz.om.common.dto.rpa;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

class AbhOrderCreationDtoTest {
    @Test
    void should_convert() {
        // given
        AbhOrderCreationDto abhOrderCreation = AbhOrderCreationDto.builder().build();
        Map<String, Object> expectedResult = Collections.emptyMap();
        Function<AbhOrderCreationDto, Map<String, Object>> converter = i -> expectedResult;

        // when
        Map<String, Object> result = abhOrderCreation.convert(converter);

        // then
        assertEquals(expectedResult, result);
    }
}
