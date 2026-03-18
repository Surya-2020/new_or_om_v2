package com.mercedesbenz.om.pub.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggerUtil {

    private LoggerUtil() {}

    public static String convertToJson(Object object) {
        try {
            var mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(object);
        }   catch (Exception exception) {
            log.info("Something went wrong during logging");
            return "";
        }
    }

    public static String convertToXml(Object object) {
        try {
            var mapper = new XmlMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(object);
        }   catch (Exception exception) {
            log.info("Something went wrong during logging");
            return "";
        }
    }
}
