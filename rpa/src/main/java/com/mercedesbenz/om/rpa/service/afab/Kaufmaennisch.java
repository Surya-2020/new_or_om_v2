package com.mercedesbenz.om.rpa.service.afab;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class Kaufmaennisch {

  @lombok.Data
  public static class Data {

    public Object bUk;
    public Object dFinal;
    public Object ustBemess;
  }

  @lombok.Data
  public static class ResData {

    public Data data;
  }

  @lombok.Data
  public static class Root {

    public ResData resData;
  }
}
