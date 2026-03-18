package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.dto.ccsconfiguration.SelectableOptionCodeDto;
import com.mercedesbenz.om.common.dto.session.SessionAlternative;
import com.mercedesbenz.om.common.dto.session.SessionAlternatives;
import com.mercedesbenz.om.common.dto.session.SessionChangeOptions;
import com.mercedesbenz.om.common.entity.Brand;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface CcsSessionService {

  SessionAlternatives buildabilityCheck(Brand brand,
                                        String vehicleId, LocalDate configurationDate, LocalDate pricingDate,
                                        Set<String> existingCodes, Set<String> mandatoryCodes, Set<String> invalidCodes,
                                        List<SelectableOptionCodeDto> sessionOptions);


  SessionAlternatives getAlternatives(String model, String configurationId, LocalDate configurationDate,
                                      LocalDate pricingDate, String market, SessionChangeOptions options,
                                      Set<String> mandatoryCodes, Set<String> invalidCodes);

  void applyAlternatives(Set<String> codes, SessionAlternative alternative, String model,
                         String market, LocalDate configurationDate, LocalDate pricingDate,
                         List<SelectableOptionCodeDto> options);
}
