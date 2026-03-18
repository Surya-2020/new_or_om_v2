package com.mercedesbenz.om.common.util;

import static java.util.Objects.nonNull;
import static com.mercedesbenz.om.common.util.OmConstants.mandatoryColumns;
import static com.mercedesbenz.om.common.util.OmConstants.columnMap;
import static com.mercedesbenz.om.common.util.OmConstants.deltaMap;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.web.multipart.MultipartFile;

import com.mercedesbenz.om.common.dto.bulkorder.BulkOrderTemplate;
import com.mercedesbenz.om.common.entity.BulkOrderDetails;
import com.mercedesbenz.om.common.entity.enumerated.BulkOrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.ConfigValidationStatus;
import com.mercedesbenz.om.common.exception.BulkOrderFileException;

@Slf4j
public class BulkOrderUtils {

    private static final List<String> errorMessages = List.of("Order cannot be placed due to missing delivery location, please contact your KAM.");

    public static List<BulkOrderTemplate> mapExcelToTemplate(MultipartFile file){
        List<BulkOrderTemplate> orders = new ArrayList<>();
        try(InputStream inputStream = file.getInputStream(); Workbook workbook = WorkbookFactory.create(inputStream))
        {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter dataFormatter = new DataFormatter();
            for(int i = 1; i <= sheet.getLastRowNum(); i++)
            {
                Row row = sheet.getRow(i);
                if(isRowEmpty(row))
                    continue;
                validateBulkOrderRow(row);
                orders.add(getTemplateFromRow(row, dataFormatter));
            }
            if(orders.isEmpty())
                throw new BulkOrderFileException("Make sure that the format matches the upload format");
        }catch (Exception e) {
            throw new BulkOrderFileException(e.getMessage());
        }
        return formatCountryCode(orders);
    }


    private static List<BulkOrderTemplate> formatCountryCode(List<BulkOrderTemplate> orders) {
        orders.forEach(order -> {
            if("'080".equals(order.getCountryCode()) || "80".equals(order.getCountryCode()))
                order.setCountryCode("080");
        });
        return orders;
    }

    private static void validateBulkOrderRow(Row row) {
        for(Integer mandatoryColumn : mandatoryColumns)
        {
            if(!isCellFilled(row.getCell(mandatoryColumn)))
                throw new BulkOrderFileException("Make sure that the format matches the upload format and mandatory column " +columnMap.get(mandatoryColumn)+ " should not be empty");
        }
    }

    public static boolean isCellFilled(Cell cell) {
        return cell != null && cell.getCellType() != CellType.BLANK;
    }

    public static boolean isRowEmpty(Row row) {
        if(Objects.isNull(row))
            return true;
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (isCellFilled(cell)) {
                return false;
            }
        }
        return true;
    }

    private static BulkOrderTemplate getTemplateFromRow(Row row, DataFormatter dataFormatter){
        
            return BulkOrderTemplate.builder()
                    .portfolioId(getPortfolioId(row))
                    .paint(getPaint(row, dataFormatter))
                    .codes(getCodes(row))
                    .requestedDeliveryDate(getRequestedDeliveryDate(row))
                    .countryCode(getCountryCode(row, dataFormatter))
                    .orderingVolume(getOrderingVolume(row))
                    .comment(getComment(row))
                    .externalOrderId(getExternalOrderId(row))
                    .deltaWeight(getDeltaWeight(row))
                    .build();
      
    }

	private static Long getPortfolioId(Row row) {
		try {
			return (long) row.getCell(0).getNumericCellValue();
		} catch (Exception exp) {
			throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(0));
		}

	}

    private static String getPaint(Row row, DataFormatter dataFormatter) {
    	try {
        return dataFormatter.formatCellValue(row.getCell(3));
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(3));
    	}
    }

    private static List<String> getCodes(Row row) {
    	try {
        return List.of(row.getCell(4).toString().trim().split(","));
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(4));
    	}
    }

    private static LocalDate getRequestedDeliveryDate(Row row) {
    	try {
        log.info("Requested Delivery Date Cell Value: {}", row.getCell(5));
            Cell cell = row.getCell(5);
            if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getLocalDateTimeCellValue().toLocalDate();
            } else {
                String dateString = cell.getStringCellValue().trim().replace("/", ".");
                return LocalDate.parse(dateString, DateTimeFormatter.ofPattern("d.M.yyyy"));
            }
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(5));
    	}
    }

    private static String getCountryCode(Row row, DataFormatter dataFormatter) {
    	try {
        return dataFormatter.formatCellValue(row.getCell(6));
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(6));
    	}
    }

    private static Integer getOrderingVolume(Row row) {
    	try {
        return (int) row.getCell(7).getNumericCellValue();
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(7));
    	}
    }

    private static String getComment(Row row) {
    	try {
        Cell comment = row.getCell(8);
        if(Objects.nonNull(comment))
            return comment.toString();
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(8));
    	}
        return null;
    }

    private static String getExternalOrderId(Row row) {
    	try {
        Cell extId = row.getCell(9);
        if(Objects.nonNull(extId))
            return extId.toString();     
    	}catch(Exception exp) {
    		throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ columnMap.get(9));
    	}
        return null;
    }
    

	private static Long getDeltaWeight(Row row) {
		try {
			Cell deltaWeight=  row.getCell(10);
			if(Objects.nonNull(deltaWeight))
	            return (long) deltaWeight.getNumericCellValue();  
		} catch (Exception exp) {
			throw new BulkOrderFileException("Make sure that the format matches the upload format for the field "
					+ deltaMap.get(10));
		}
		return null;
	}

    public static Boolean isExcelFile(String fileName){
        return Objects.nonNull(fileName) && (fileName.endsWith(".xls") || fileName.endsWith(".xlsx"));
    }


	public static boolean checkIfAllDetailsAreGreen(List<BulkOrderDetails> bulkOrderDetailList) {
		return nonNull(bulkOrderDetailList) && !bulkOrderDetailList.isEmpty()
				&& bulkOrderDetailList.stream().filter(Objects::nonNull)
						.allMatch(details -> ConfigValidationStatus.GREEN.equals(details.getValidationStatus()));

	}
	
	public static boolean checkIfAllOrdersAreProcessed(List<BulkOrderDetails> bulkOrderDetailList) {
		if (nonNull(bulkOrderDetailList) && !bulkOrderDetailList.isEmpty()) {
			var processedCount = bulkOrderDetailList.stream()
					.filter(details -> nonNull(details.getOrderStatus())
							&& (BulkOrderStatus.CREATED.equals(details.getOrderStatus())
									|| BulkOrderStatus.FAILED.equals(details.getOrderStatus())) )
					.count();
			return processedCount == bulkOrderDetailList.size();
		}

		return false;
	}
	
	public static boolean checkIfAllOrdersAreInActive(List<BulkOrderDetails> bulkOrderDetailList) {
		if (nonNull(bulkOrderDetailList) && !bulkOrderDetailList.isEmpty()) {
			return bulkOrderDetailList.stream()
					.allMatch(details -> Boolean.FALSE.equals(details.getIsActive()));
		}
		return false;
	}

    public static boolean isErrorMessageValidForUi(String errorMsg) {
        return nonNull(errorMsg) && errorMessages.stream().anyMatch(errorMsg::startsWith);
    }
}
