package com.mercedesbenz.om.rpa.service.afab;

import java.util.ArrayList;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class Technik {

  @lombok.Data
  public static class Data {

    public String cDok;
    public ArrayList<Object> code;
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
