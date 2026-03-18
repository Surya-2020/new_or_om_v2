package com.mercedesbenz.om.common.export.service.csv.impl;

import static com.mercedesbenz.om.common.enumeration.FileType.CSV;
import static org.apache.commons.csv.CSVFormat.DEFAULT;

import com.mercedesbenz.om.common.enumeration.FileType;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import com.mercedesbenz.om.common.export.service.csv.CsvExportService;
import com.mercedesbenz.om.common.export.service.excel.impl.ExcelExportServiceImpl;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class CsvExportServiceImpl implements CsvExportService {

  @Override
  public byte[] export(List<String> headers, List<? extends BaseContentHolder> content) {
    return export(headers, content, DEFAULT);
  }

  @Override
  @SneakyThrows
	public byte[] export(List<String> headers, List<? extends BaseContentHolder> content, CSVFormat format) {
		try (var out = new ByteArrayOutputStream();) {
			out.write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });
			var writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
			var csvPrinter = new CSVPrinter(new PrintWriter(writer),
					format.builder().setHeader(headers.toArray(new String[0])).build());

			for (BaseContentHolder holder : content) {
				csvPrinter.printRecord(holder.getContent());
			}
			csvPrinter.flush();
			return out.toByteArray();
		} catch (Exception e) {
			log.error("Failed to export CSV file", e);
			throw new RuntimeException("Failed to export CSV file", e);
		}
	}

	@Override
	@SneakyThrows
	public byte[] export(List<String> headers, List<List<?>> content, char customDelimiter) {
		try (var out = new ByteArrayOutputStream();) {
			out.write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });
			var writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
			var csvPrinter = new CSVPrinter(new PrintWriter(writer),
					configureCSVFormatHeader(headers, customDelimiter));

			for (List<?> element : content) {
				csvPrinter.printRecord(element.toArray());
			}
			csvPrinter.flush();
			return out.toByteArray();
		} catch (Exception e) {
			log.error("Failed to export CSV file", e);
			throw new RuntimeException("Failed to export CSV file", e);
		}
	}

  @SuppressWarnings("deprecation")
  private CSVFormat configureCSVFormatHeader(List<String> headers, char customDelimiter) {
    if (!(CollectionUtils.isEmpty(headers))) {
      return CSVFormat.EXCEL
          .withHeader(headers.toArray(new String[0]))
          .withDelimiter(customDelimiter);
    }
    return CSVFormat.EXCEL
        .withSkipHeaderRecord()
        .withDelimiter(customDelimiter);
  }

  public boolean isApplicableTo(FileType fileType) {
    return CSV == fileType;
  }
}
