package com.mercedesbenz.om.rpa.service.afab;

/**
 * Removed commented out lines because of sonar, if ever needed look into history.
 */
public class Termine {

  @lombok.Data
  public static class Data {

    public String cProdNr;
    public Object dAendErr;
    public Object dEchdIn;
    public Object dFertErr;
    public Object dFertIst;
    public Object dGltBatErr;
    public Object dVersIsta;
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
