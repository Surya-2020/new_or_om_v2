package com.mercedesbenz.om.common.export.util;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static com.mercedesbenz.om.common.util.OmConstants.BLANK;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;
import static com.mercedesbenz.om.common.util.OmConstants.SPACE;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.joining;

import java.util.List;
import java.util.stream.Collectors;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.util.OmConstants;

public class FormatCodesUtil {

	public static String formatCodesDescription(List<VehicleConfigurationEquipmentDto> options) {
		return options.stream().filter(code -> nonNull(code.getCode()) && !code.getCode().isBlank())
				.map(code -> code.getCode() + " [" + ofNullable(code.getName()).orElse(BLANK) + "]").sorted()
				.collect(joining(COMMA + SPACE));
	}

	public static String formatCodes(List<VehicleConfigurationEquipmentDto> options, String fileType) {
		return options.stream().map(VehicleConfigurationEquipmentDto::getCode)
				.filter(code -> nonNull(code) && !code.isBlank()).sorted()
				.collect(Collectors.joining(CSV.name().equalsIgnoreCase(fileType) ? SPACE : OmConstants.COMMA));
	}

}
