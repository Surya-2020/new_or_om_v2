package com.mercedesbenz.om.common.export.service.excel;

import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;

public interface ExcelExportService {

	byte[] export(List<String> headers, List<? extends BaseContentHolder> content, String sheetName);

	void writeDataToExcel(CellStyle textCellStyle, SXSSFWorkbook workbook, SXSSFSheet sheet,
			String sheetName, List<? extends BaseContentHolder> content, int batchSize);

	byte[] generateExcelByteArray(SXSSFWorkbook workbook) throws IOException;

	SXSSFSheet createExcelWithHeaders(String sheetName, List<String> headers, SXSSFWorkbook workbook);

	CellStyle createTextCellStyle(SXSSFWorkbook workbook);

	CellStyle createTextCellStyle(XSSFWorkbook workbook);
}
