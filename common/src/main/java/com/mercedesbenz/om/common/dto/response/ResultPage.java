package com.mercedesbenz.om.common.dto.response;

import com.mercedesbenz.om.common.dto.page.PageableRequest;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Data
public class ResultPage<T> {
    private List<T> content;
    private ResultPageable pageable;

    public ResultPage(Page<T> page) {
        this.content = page.getContent();
        this.pageable = new ResultPageable(
                getPageNumber(page.getPageable()),
                getPageSize(page.getPageable()),
                page.getTotalElements(),
                page.getTotalPages());
    }

    public ResultPage(List<T> content, Page<?> page) {
        this.content = content;
        this.pageable = new ResultPageable(
                getPageNumber(page.getPageable()),
                getPageSize(page.getPageable()),
                page.getTotalElements(),
                page.getTotalPages());
    }

    public ResultPage(List<T> content, ResultPageable resultPageable) {
        this.content = content;
        this.pageable = resultPageable;
    }

    public ResultPage(List<T> content, PageableRequest pageableRequest) {
        var pageNumber = pageableRequest.getPageable().getPageNumber();
        var pageSize = pageableRequest.getPageable().getPageSize();
        this.content = content.subList(pageNumber * pageSize, Math.min((pageNumber + 1) * pageSize, content.size()));
        this.pageable = new ResultPageable(
                pageNumber,
                pageSize,
                content.size(),
                (int) Math.ceil(content.size() / (double) pageSize)
        );
    }

    private int getPageSize(Pageable pageable) {
        return pageable.isPaged() ? pageable.getPageSize() : 0;
    }

    private int getPageNumber(Pageable pageable) {
        return pageable.isPaged() ? pageable.getPageNumber() : 0;
    }

    @Data
    @AllArgsConstructor
    class ResultPageable {
        private int pageNumber;
        private int pageSize;
        private long totalElements;
        private long totalPages;
    }
}
