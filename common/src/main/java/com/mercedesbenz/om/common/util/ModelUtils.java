package com.mercedesbenz.om.common.util;

public class ModelUtils {

    public static String getModels(String baumuster, String nst) {
        return baumuster +
                OmConstants.UNDERSCORE +
                nst;
    }
}
