package com.mercedesbenz.om.common.enumeration;

import static java.util.stream.Stream.of;
import static org.springframework.http.MediaType.parseMediaType;
import static org.thymeleaf.util.StringUtils.equalsIgnoreCase;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;

@RequiredArgsConstructor
public enum FileType {
  CSV(".csv", parseMediaType("application/csv")),
  PDF(".pdf", parseMediaType("application/pdf")),
  XLSX(".xlsx", parseMediaType("application/xlsx"));

  private final String extension;
  private final MediaType mediaType;

  @JsonIgnore
  public String getExtension() {
    return this.extension;
  }

  @JsonIgnore
  public MediaType getMediaType() {
    return this.mediaType;
  }

  @JsonIgnore
  public static FileType fromText(String text) {
    return of(FileType.values())
        .filter(fileType -> equalsIgnoreCase(text, fileType.name()))
        .findFirst()
        .orElse(null);

  }
}
