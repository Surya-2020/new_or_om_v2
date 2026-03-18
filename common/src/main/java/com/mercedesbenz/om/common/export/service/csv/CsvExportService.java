package com.mercedesbenz.om.common.export.service.csv;

import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import java.util.List;
import org.apache.commons.csv.CSVFormat;

public interface CsvExportService {

  byte[] export(List<String> headers, List<? extends BaseContentHolder> content);

  byte[] export(List<String> headers, List<? extends BaseContentHolder> content, CSVFormat format);

  byte[] export(List<String> headers, List<List<?>> content, char semicolon);
}
