package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.exception.ConfigurationNotFoundException;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@UtilityClass
public class BaumusterUtil {
    public String getNSTNumber(String source) {
        var matcher = getMatch(source);
        return matcher.group(2);
    }

    public Integer getBaumusterNumber(String source) {
        var matcher = getMatch(source);
        return Integer.valueOf(matcher.group(1));
    }

    private Matcher getMatch(String source) {
        var pattern = Pattern.compile(OmConstants.BAUMUSTER_PATTERN);
        var matcher = pattern.matcher(source);
        if (!matcher.find()) {
            throw new ConfigurationNotFoundException("Vehicle id didn't match the pattern - " +
                    "e.g. 'de_DE__12345678_123__0-AB1'; Current value is " + source);
        }
        return matcher;
    }

    public List<String> getAllPrefixes(String source) {
        var prefixes = IntStream.rangeClosed(1, source.length())
                .mapToObj(i -> source.substring(0, i))
                .collect(Collectors.toList());
        prefixes.add(OmConstants.WILDCARD);
        return prefixes;
    }
}
