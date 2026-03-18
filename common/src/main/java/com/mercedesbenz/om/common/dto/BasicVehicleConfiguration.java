package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BasicVehicleConfiguration {
    private Map<String, List<BasicVehicleConfigurationOption>> options;
}
