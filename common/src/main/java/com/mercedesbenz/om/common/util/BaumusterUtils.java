package com.mercedesbenz.om.common.util;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.mercedesbenz.om.common.util.OmConstants.WILDCARD;

public class BaumusterUtils {

    public static String first4Digits(String baumuster) {
        if (baumuster.length() < 4) {
            throw new IllegalArgumentException("baumuster value is less than 4 characters");
        }
        return baumuster.substring(0, 4);
    }

    public static List<String> getAllPrefixes(String source) {
        var prefixes = IntStream.rangeClosed(1, source.length())
                .mapToObj(i -> source.substring(0, i))
                .collect(Collectors.toList());
        prefixes.add(WILDCARD);
        return prefixes;
    }

}
