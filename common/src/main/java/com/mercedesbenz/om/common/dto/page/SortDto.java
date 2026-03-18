package com.mercedesbenz.om.common.dto.page;

import com.mercedesbenz.om.common.exception.InvalidPagination;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SortDto {
    private String field;
    private boolean order;

    public String getField() {
        return Optional.ofNullable(field)
                       .orElseThrow(InvalidPagination::new);
    }
}
