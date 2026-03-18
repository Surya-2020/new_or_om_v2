package com.mercedesbenz.om.rpa.service.afab;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class Startup {

  @lombok.Data
  public static class Data {

    public WindowNo windowNo;
  }

  @lombok.Data
  public static class ResData {

    public Data data;
  }

  @lombok.Data
  public static class Root {

    public ResData resData;
  }

  @lombok.Data
  public static class WindowNo {

    public int currentWindowNo;
    public int maxWindowNumber;
    public boolean validated;
    public String webClientId;
  }

}
