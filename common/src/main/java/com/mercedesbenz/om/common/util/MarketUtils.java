package com.mercedesbenz.om.common.util;

import static com.mercedesbenz.om.common.util.OmConstants.DASH;
import static com.mercedesbenz.om.common.util.OmConstants.UNDERSCORE;

public class MarketUtils {

  private MarketUtils() {
  }

  public static String getMarket(String language, String countryMarket, String dataPool) {
    return language.toLowerCase() +
        UNDERSCORE +
        countryMarket.toUpperCase() +
        DASH +
        dataPool.toUpperCase();
  }

  public static String getMarket(String language, String targetMarket) {
    return language.toLowerCase() +
        UNDERSCORE +
        targetMarket.toUpperCase();
  }
  
  public static String getMarketForOnlineCode(String organization, String targetMarket) {
	    return organization.toUpperCase() +
	    		DASH +
	        targetMarket.toUpperCase();
	  }
}
