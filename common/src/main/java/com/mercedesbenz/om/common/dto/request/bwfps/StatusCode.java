package com.mercedesbenz.om.common.dto.request.bwfps;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusCode {
    @JacksonXmlText
    private String status = "OK";

    @JacksonXmlProperty(isAttribute = true, localName = "CODE")
    private int code = 0;
}
