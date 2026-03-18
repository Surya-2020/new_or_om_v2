package com.mercedesbenz.om.common.export.service.pdf;


import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;

public interface PdfExportService {

  byte[] export(String templateName, BaseContentHolder data);
}
