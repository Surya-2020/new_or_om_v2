package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.mercedesbenz.om.common.util.OmConstants.COLOR_CODE_PREFIX;

@Slf4j
public class ConfigurationUtils {
    public static String buildConfigurationIdForConfigurator(List<SelectableOptionCodeDto> options) {
        return options.stream()
                .collect(Collectors.groupingBy(
                        SelectableOptionCodeDto::getCodeType,
                        Collectors.mapping(
                                SelectableOptionCodeDto::getCode,
                                Collectors.toList())))
                .entrySet().stream()
                .map(e ->
                        e.getKey() + "-" + String.join("-", e.getValue().stream().sorted().toList())
                )
                .collect(Collectors.joining("_"));
    }

    public static String buildConfigurationId(List<VehicleConfigurationEquipmentDto> options) {
        return options.stream()
                .collect(Collectors.groupingBy(
                        VehicleConfigurationEquipmentDto::getCodeType,
                        Collectors.mapping(e -> e.getCode().startsWith(COLOR_CODE_PREFIX) ? e.getCode().substring(3) : e.getCode(),
                                Collectors.toList())))
                 .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .filter(e -> (!e.getValue().isEmpty() || !e.getValue().contains("")) && !e.getKey().isBlank())
                .map(e -> {
                            Collections.sort(e.getValue());
                            return e.getKey() + "-" + String.join("-", e.getValue());
                        }
                )
               .collect(Collectors.joining("_"));
    }
    
    public static String buildVehicleId(String model, String marketId, List<SelectableOptionCodeDto> options) {
        return String.join("__", marketId.trim(), model.trim(), options.stream()
                .collect(Collectors.groupingBy(
                        SelectableOptionCodeDto::getCodeType,
                        Collectors.mapping(
                                SelectableOptionCodeDto::getCode,
                                Collectors.toList())))
                .entrySet().stream()
                .map(e ->
                        e.getKey() + "-" + String.join("-", e.getValue().stream().sorted().toList())
                )
                .collect(Collectors.joining("_")));
    }
    
    public static String buildVehicleIdForVehicleConfigurationEquipment(String model, String marketId, List<VehicleConfigurationEquipmentDto> options) {
        return String.join("__", marketId.trim(), model.trim(), options.stream()
                .collect(Collectors.groupingBy(
                        VehicleConfigurationEquipmentDto::getCodeType,
                        Collectors.mapping(e -> e.getCode().startsWith(COLOR_CODE_PREFIX) ? e.getCode().substring(3) : e.getCode(),
                                Collectors.toList())))
                 .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .filter(e -> !e.getValue().isEmpty() && !e.getKey().isBlank())
                .map(e -> {
                            Collections.sort(e.getValue());
                            return e.getKey() + "-" + String.join("-", e.getValue());
                        }
                )
               .collect(Collectors.joining("_")));
    }
}
