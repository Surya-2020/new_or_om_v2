package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.ACTIVE;
import static org.apache.commons.lang3.StringUtils.deleteWhitespace;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.StockVehicleCommissionNumber;
import com.mercedesbenz.om.common.repository.StockVehicleCommissionNumberRepository;
import com.mercedesbenz.om.common.service.BrandService;
import com.mercedesbenz.om.common.service.StockVehicleCommissionNumberService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockVehicleCommissionNumberServiceImpl implements
    StockVehicleCommissionNumberService {

  private final BrandService brandService;
  private final StockVehicleCommissionNumberRepository repository;

  public static final String AUFTRAGSNUMMER = "Auftragsnummer";
  public static final String NEUE_MB_AUFTRAGSNUMMER = "neue MB-Auftragsnummer";
  public static final Integer FIRST_SHEET_INDEX = 0;

  @Override
  @Transactional
  public HttpStatus uploadExcel(MultipartFile file, long brandId) {
    if (file.isEmpty()) {
      log.warn("The supplied file is empty.");
      return HttpStatus.BAD_REQUEST;
    }

    var brand = brandService.findById(brandId);

    try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
      if (!isValidExcel(workbook)) {
        return HttpStatus.BAD_REQUEST;
      }
      var sheet = workbook.getSheetAt(FIRST_SHEET_INDEX);
      var parsedEntries = parseExcel(sheet, brand);
      disableAllByBrandId(brandId);
      repository.saveAll(parsedEntries);
      return HttpStatus.CREATED;
    } catch (NotOfficeXmlFileException e) {
      log.warn("The supplied file is not a valid OOXML file.", e);
      return HttpStatus.BAD_REQUEST;
    } catch (IOException e) {
      return HttpStatus.INTERNAL_SERVER_ERROR;
    }
  }

  @Override
  public void disableAllByBrandId(long brandId) {
    log.info("Disabling all StockVehicleCommissionNumber entries with brandId: {}", brandId);
    var entities = repository.findAllByBrand_Id(brandId);
    entities.forEach(entity -> entity.setActive(false));
    repository.saveAll(entities);
  }

  private List<StockVehicleCommissionNumber> parseExcel(Sheet sheet, Brand brand) {
    var parsedObjects = new ArrayList<StockVehicleCommissionNumber>();
    var dataFormatter = new DataFormatter();
    var auftragsnummerColumnIndex = -1;
    var neueMBAuftragsnummerColumnIndex = -1;
    var headerRow = sheet.getRow(0);
    var cellIterator = headerRow.cellIterator();

    while (cellIterator.hasNext()) {
      var cell = cellIterator.next();
      var header = cell.getStringCellValue()
                       .trim();
      if (AUFTRAGSNUMMER.equalsIgnoreCase(header)) {
        auftragsnummerColumnIndex = cell.getColumnIndex();
      } else if (NEUE_MB_AUFTRAGSNUMMER.equalsIgnoreCase(header)) {
        neueMBAuftragsnummerColumnIndex = cell.getColumnIndex();
      }
    }

    for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
      var row = sheet.getRow(rowIndex);
      if (row == null || row.getPhysicalNumberOfCells() == 0) {
        continue;
      }

      var auftragsnummerCell = row.getCell(auftragsnummerColumnIndex);
      var neueMBAuftragsnummerCell = row.getCell(neueMBAuftragsnummerColumnIndex);
      if (auftragsnummerCell == null || neueMBAuftragsnummerCell == null ||
          auftragsnummerCell.getCellType() == CellType.BLANK
          || neueMBAuftragsnummerCell.getCellType() == CellType.BLANK) {
        continue;
      }

      parsedObjects.add(StockVehicleCommissionNumber.builder()
                                                    .stockVehicleNumber(deleteWhitespace(
                                                        dataFormatter.formatCellValue(
                                                            auftragsnummerCell)))
                                                    .commissionNumber(deleteWhitespace(
                                                        dataFormatter.formatCellValue(
                                                            neueMBAuftragsnummerCell)))
                                                    .active(ACTIVE)
                                                    .brand(brand)
                                                    .build());
    }
    return parsedObjects;
  }

  private boolean isValidExcel(Workbook workbook) {
    if (Objects.isNull(workbook) || workbook.getNumberOfSheets() == 0) {
      log.warn("Invalid workbook or workbook contains no sheets.");
      return false;
    }

    var sheet = workbook.getSheetAt(0);
    if (Objects.isNull(sheet)) {
      log.warn("Excel sheet is null.");
      return false;
    }

    var headerRow = sheet.getRow(0);
    if (Objects.isNull(headerRow)) {
      log.warn("Excel header row is missing.");
      return false;
    }

    var expectedColumnNames = Set.of(AUFTRAGSNUMMER.toLowerCase(),
        NEUE_MB_AUFTRAGSNUMMER.toLowerCase());
    var foundColumnNames = new HashSet<String>();
    for (int cellIndex = 0; cellIndex < headerRow.getLastCellNum(); cellIndex++) {
      var cell = headerRow.getCell(cellIndex);
      if (Objects.isNull(cell)) {
        log.warn("Column {} in Excel header is missing.", cellIndex);
        return false;
      }
      var columnName = cell.getStringCellValue()
                           .toLowerCase();
      if (expectedColumnNames.contains(columnName)) {
        foundColumnNames.add(columnName);
      }
    }

    if (!foundColumnNames.containsAll(expectedColumnNames)) {
      log.warn(String.format("Missing required Excel columns in header. Expected: %s, Found: %s",
          expectedColumnNames.stream()
                             .map(String::toUpperCase)
                             .collect(Collectors.joining(", ")),
          foundColumnNames.stream()
                          .map(String::toUpperCase)
                          .collect(Collectors.joining(", "))));
      return false;
    }
    return true;
  }
}
