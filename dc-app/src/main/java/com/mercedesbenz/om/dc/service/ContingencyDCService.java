package com.mercedesbenz.om.dc.service;


import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import java.util.List;

public interface ContingencyDCService {

  List<ContingencyDto> process(List<ContingencyDto> message);

  ContingencyDto process(ContingencyDto contingencyDto);

}
