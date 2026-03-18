package com.mercedesbenz.om.common.dto.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;

@Data
public class PageableResponse<T> {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Paginated content")
    private List<T> content;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the number of the page retrieved", example = "1")
    private int pageNumber;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the size of the page retrieved", example = "1")
    private int pageSize;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the total number of entries", example = "9")
    private long totalElements;
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Contains the total number of pages", example = "9")
    private long totalPages;

    public PageableResponse() {
        this.content = new ArrayList<>();
        this.pageNumber = 1;
        this.pageSize = 0;
        this.totalPages = 0;
    }

    public PageableResponse(Page<T> page) {
        this.content = page.getContent();
        this.pageNumber = getPageNumber(page.getPageable());
        this.pageSize = getPageSize(page.getPageable());
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
    }

    private int getPageSize(org.springframework.data.domain.Pageable pageable) {
        return pageable.isPaged() ? pageable.getPageSize() : 0;
    }

    private int getPageNumber(org.springframework.data.domain.Pageable pageable) {
        return pageable.isPaged() ? pageable.getPageNumber() + 1 : 0;
    }
}
