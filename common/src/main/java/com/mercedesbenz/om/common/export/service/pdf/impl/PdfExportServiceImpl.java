package com.mercedesbenz.om.common.export.service.pdf.impl;

import static com.mercedesbenz.om.common.enumeration.FileType.PDF;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lowagie.text.pdf.BaseFont;
import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.export.service.pdf.PdfExportService;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.xhtmlrenderer.pdf.ITextRenderer;


@Slf4j
@Service
public record PdfExportServiceImpl(SpringTemplateEngine springTemplateEngine) implements
    PdfExportService {

  @SneakyThrows
  public byte[] export(String templateName, BaseContentHolder contentHolder) {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    var data = objectMapper.convertValue(contentHolder, HashMap.class);
    var context = new Context();
    context.setVariables(data);
    var htmlContent = springTemplateEngine.process(templateName, context);
    var byteArrayOutputStream = new ByteArrayOutputStream();
    var renderer = new ITextRenderer(500f / 3f, 20);
    renderer.getFontResolver()
            .addFont("/static/fonts/Cambria.ttf", BaseFont.IDENTITY_H, BaseFont.NOT_EMBEDDED);
    renderer.getFontResolver()
            .addFont("/static/fonts/Cambria Bold.ttf", BaseFont.IDENTITY_H, BaseFont.NOT_EMBEDDED);
    renderer.setDocumentFromString(htmlContent);
    renderer.layout();
    renderer.createPDF(byteArrayOutputStream, false);
    renderer.finishPDF();
    return byteArrayOutputStream.toByteArray();
  }

  public boolean isApplicableTo(FileType fileType) {
    return PDF == fileType;
  }
}