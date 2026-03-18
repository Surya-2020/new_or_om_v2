package com.mercedesbenz.om.rpa.exception;

public class InvalidData extends RuntimeException {

  public static final String MSG = "Invalid field(s): `%s`. ";
  public static final String DESCRIPTION = "Description: `%s`";

  public InvalidData(String element, String description) {
    super(String.format(MSG, element)
                .concat(String.format(DESCRIPTION, description)));
  }
}
