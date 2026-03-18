package com.mercedesbenz.om.rpa.service.afab;

import java.util.ArrayList;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class Versand {

  @lombok.Data
  public static class Data {

    public ArrayList<Lk> lk;
  }

  @lombok.Data
  public static class Root {

    public ResData resData;
  }

  @lombok.Data
  public static class Lk {

    public String lkAbschn;
    public Object lkDPlan;
    public Object lkDSoll;
  }

  @lombok.Data
  public static class ResData {

    public Data data;
  }
}
