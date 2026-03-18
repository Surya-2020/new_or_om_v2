package com.mercedesbenz.om.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.repository.StockVehicleCommissionNumberRepository;
import com.mercedesbenz.om.common.service.impl.StockVehicleCommissionNumberServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
public class StockVehicleCommissionNumberServiceImplTest {

    private static final String EXCEL_NAME = "Excel file name";
    @Mock
    private StockVehicleCommissionNumberRepository repository;
    @Mock
    private BrandService brandService;

    @InjectMocks
    private StockVehicleCommissionNumberServiceImpl service;

    @Test
    public void testUploadExcelInvalidFile() {
        MultipartFile mockFile = new MockMultipartFile(EXCEL_NAME, new byte[10]);
        when(brandService.findById(anyLong())).thenReturn(mock(Brand.class));
        HttpStatus result = service.uploadExcel(mockFile, 1L);

        assertEquals(HttpStatus.BAD_REQUEST, result);
        verify(repository, times(0)).saveAll(any());
    }
}
