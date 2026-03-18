package com.mercedesbenz.om.rpa.service.afab;

import java.util.ArrayList;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class GU {

  @lombok.Data
  public static class Data {

    public ArrayList<Gu> gu;
  }

  @lombok.Data
  public static class Gu {

    public String abhName;
    public String abhNr;
    public Object aufbPr;
    public Object ergRegi;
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
