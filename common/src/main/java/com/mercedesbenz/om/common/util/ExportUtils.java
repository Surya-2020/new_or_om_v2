package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.joining;

public class ExportUtils {
    public static String getCodes(List<SelectableOptionCodeDto> codes, String regex) {
        return codes.stream()
                .map(SelectableOptionCodeDto::getCode)
                .collect(joining(regex));
    }

    public static String getCodeDescriptions(List<SelectableOptionCodeDto> codes, String regex) {
        return codes.stream()
                .map(code -> code.getCode()
                        + " ["
                        + Optional.ofNullable(code.getName()).orElse("")
                        + "]")
                .collect(joining(regex));
    }

    public static String getPrice(List<SelectableOptionCodeDto> codes) {
        return String.valueOf(codes.stream()
                .map(SelectableOptionCodeDto::getPriceInformation)
                .filter(Objects::nonNull)
                .map(price -> ofNullable(price.getNetPrice()).orElse(0d))
                .mapToDouble(Double::doubleValue)
                .sum());
    }
}
