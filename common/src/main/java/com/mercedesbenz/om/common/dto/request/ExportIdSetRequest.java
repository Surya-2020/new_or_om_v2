package com.mercedesbenz.om.common.dto.request;

import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.enumeration.FileType;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@NoArgsConstructor
public class ExportIdSetRequest<T> extends IdSetRequest<T> {

  private FileType fileType;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate referenceDate;

  @Builder
  public ExportIdSetRequest(List<T> ids, FileType fileType) {
    super(ids);
    this.fileType = fileType;
  }

  @Builder
  public ExportIdSetRequest(List<T> ids, LocalDate referenceDate) {
    super(ids);
    this.referenceDate = referenceDate;
  }

  @Builder
  public ExportIdSetRequest(List<T> ids, FileType fileType, LocalDate referenceDate) {
    super(ids);
    this.fileType = fileType;
    this.referenceDate = referenceDate;
  }


  @Builder
  public ExportIdSetRequest(List<T> ids) {
    super(ids);
  }

  public void validateFileType(FileType... allowedFileTypes) {
    if (isNotEmpty(asList(allowedFileTypes))) {
      if (stream(allowedFileTypes)
          .noneMatch(type -> type == fileType)) {
        throw new IllegalArgumentException("Unsupported file type: " + fileType);
      }
    }
  }
}
