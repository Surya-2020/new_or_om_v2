package com.mercedesbenz.om.common.dto.ccsconfiguration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentCategoryDto {
    private String categoryId;
    private Integer categorySortId;
    private String categoryName;
    private String cardinality;
    private List<ComponentCategoryDto> subcategories;
    private List<String> componentIds;

    public List<String> getAllOptions() {
        List<String> options = new ArrayList<>();
        getAllOptionsFromChildrenNodes(options);
        return options;
    }

    public void getAllOptionsFromChildrenNodes(List<String> options) {
        Optional.ofNullable(componentIds)
                .ifPresent(options::addAll);

        Optional.ofNullable(subcategories)
                .ifPresent(subcategory ->
                        subcategory.forEach(category -> category.getAllOptionsFromChildrenNodes(options)));
    }
}
