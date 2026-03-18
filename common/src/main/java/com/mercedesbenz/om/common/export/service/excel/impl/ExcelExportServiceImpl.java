package com.mercedesbenz.om.common.export.service.excel.impl;

import static com.mercedesbenz.om.common.enumeration.FileType.XLSX;
import static java.util.Objects.nonNull;
import static java.util.stream.IntStream.range;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.export.service.excel.ExcelExportService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ExcelExportServiceImpl implements ExcelExportService {

  @Override
  public byte[] export(List<String> headers, List<? extends BaseContentHolder> content,
      String sheetName) {
	log.info("ExcelExportService XLSX file creation started");
    try (var workbook = new XSSFWorkbook()) {
      //workbook.setCompressTempFiles(true);
      log.info("ExcelExportService XLSX workbook is created");   	
      var sheet = workbook.createSheet(sheetName);
      log.info("ExcelExportService XLSX sheet is created");
      var headerCellStyle = createHeaderCellStyle(workbook);
      log.info("ExcelExportService XLSX header style is created");
      var textCellStyle = createTextCellStyle(workbook);
      log.info("ExcelExportService XLSX cell style is created");
      createHeaderRow(sheet, headers, headerCellStyle);
      log.info("ExcelExportService XLSX header is created");
      createDataRows(sheet, content, textCellStyle);
      log.info("ExcelExportService XLSX data is created");

      try (var out = new ByteArrayOutputStream()) {
        workbook.write(out);
      //  workbook.dispose();
        return out.toByteArray();
      }
	} catch (Exception e) {
		e.printStackTrace();
		log.error("Failed to export Excel file", e);
		throw new RuntimeException("Failed to export Excel file", e);
	}
//	} catch (IOException e) {
//		log.error("Failed to export Excel file", e);
//		throw new RuntimeException("Failed to export Excel file", e);
//	}
  }

  private CellStyle createHeaderCellStyle(XSSFWorkbook workbook) {
    var headerFont = workbook.createFont();
    headerFont.setBold(true);

    var headerCellStyle = workbook.createCellStyle();
    headerCellStyle.setFont(headerFont);

    return headerCellStyle;
  }

    private CellStyle createHeaderCellStyleSxssfWorkbook(SXSSFWorkbook workbook) {
        var headerFont = workbook.createFont();
	headerFont.setFontName("Arial");  
        headerFont.setBold(true);

        var headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);

        return headerCellStyle;
    }

  @Override
  public CellStyle createTextCellStyle(SXSSFWorkbook workbook) {
    var textCellStyle = workbook.createCellStyle();
    var format = workbook.createDataFormat();
    textCellStyle.setDataFormat(format.getFormat("@"));
    return textCellStyle;
  }

    @Override
    public CellStyle createTextCellStyle(XSSFWorkbook workbook) {
        var textCellStyle = workbook.createCellStyle();
        var format = workbook.createDataFormat();
        textCellStyle.setDataFormat(format.getFormat("@"));
        return textCellStyle;
    }


  private void createHeaderRow(Sheet sheet, List<String> headers, CellStyle headerCellStyle) {
    var headerRow = sheet.createRow(0);

    range(0, headers.size())
        .forEach(i -> {
          var cell = headerRow.createCell(i);
          cell.setCellValue(headers.get(i));
          cell.setCellStyle(headerCellStyle);
        });
  }

  private void createDataRows(Sheet sheet, List<? extends BaseContentHolder> content,
      CellStyle textCellStyle) {
    range(0, content.size())
        .forEach(i -> {
          var row = sheet.createRow(i + 1); // Start from the second row
          var rowData = content.get(i)
                               .getContent();

          range(0, rowData.length)
              .forEach(j -> {
                var cell = row.createCell(j);
                setCellValue(cell, rowData[j], textCellStyle);
              });
//			if (i % 500 == 0) {
//			try {
//				((SXSSFSheet) sheet).flushRows(500);
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//			System.gc();
//		}
		if (i % 500 == 0) {
			sheet.getWorkbook().getCreationHelper().createFormulaEvaluator().clearAllCachedResultValues();
			System.gc();
		}
        });
  }


  private void setCellValue(Cell cell, Object value, CellStyle textCellStyle) {
    if (value instanceof String s) {
      cell.setCellValue(s);
      cell.setCellStyle(textCellStyle);
    } else if (value instanceof Double d) {
      cell.setCellValue(d);
    } else if (value instanceof Integer i) {
      cell.setCellValue(i);
    } else if (value instanceof Long l) {
      cell.setCellValue(l);
    } else if (value instanceof Boolean b) {
      cell.setCellValue(b);
    } else {
      cell.setCellValue(nonNull(value) ? value.toString() : StringUtils.EMPTY);
      cell.setCellStyle(textCellStyle);
    }
  }

  public boolean isApplicableTo(FileType fileType) {
    return XLSX == fileType;
  }
  
	@Override
	public SXSSFSheet createExcelWithHeaders(String sheetName, List<String> headers, SXSSFWorkbook workbook) {
		try {
			log.info("ExcelExportService XLSX BATCH header creation started");
			var sheet = workbook.createSheet(sheetName);
			log.info("ExcelExportService XLSX BATCH sheet created");
			var headerCellStyle = createHeaderCellStyleSxssfWorkbook(workbook);
			log.info("ExcelExportService XLSX BATCH header style created");
			createHeaderRow(sheet, headers, headerCellStyle);
			log.info("ExcelExportService XLSX BATCH header created");
			return sheet;
		 } catch (Exception e) {
			e.printStackTrace();
			log.error("Failed to export Excel file", e);
			throw new RuntimeException("Failed to export Excel file", e);
		}
	}

	@Override
	public void writeDataToExcel(CellStyle textCellStyle,SXSSFWorkbook workbook, SXSSFSheet sheet, String sheetName,
			List<? extends BaseContentHolder> content, int batchSize) {
		log.info("ExcelExportService XLSX BATCH sheet content writing started");
		//var textCellStyle = createTextCellStyle(workbook);
		int startRowNum = sheet.getLastRowNum() > 0 ? sheet.getLastRowNum() + 1 : 1; // Get last written row
		range(0, content.size()).forEach(i -> {
			var row = sheet.createRow(startRowNum + i);
			var rowData = content.get(i).getContent();

			range(0, rowData.length).forEach(j -> {
				var cell = row.createCell(j);
				setCellValue(cell, rowData[j], textCellStyle);
			});
			if (i % 500 == 0) {
				try {
					(sheet).flushRows(500);
				} catch (IOException e) {
					e.printStackTrace();
				}
				System.gc();
			}
//			if (i % 500 == 0) {
//				sheet.getWorkbook().getCreationHelper().createFormulaEvaluator().clearAllCachedResultValues();
//				System.gc();
//			}
		});
		log.info("ExcelExportService XLSX BATCH sheet content writing completed");
	}

	@Override
	public byte[] generateExcelByteArray(SXSSFWorkbook workbook) throws IOException {
		try (var out = new ByteArrayOutputStream()) {
			log.info("ExcelExportService XLSX BATCH file generation started");
			workbook.write(out);
			workbook.dispose();
			log.info("ExcelExportService XLSX BATCH file generation completed");
			return out.toByteArray();
		} catch (IOException e) {
			log.error("Failed to export Excel file", e);
			throw new RuntimeException("Failed to export Excel file", e);
		}finally {
			if(workbook != null) {
				try {
					workbook.close();
				}catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	
}
