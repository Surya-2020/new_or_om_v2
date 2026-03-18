package com.mercedesbenz.om.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mercedesbenz.om.common.entity.ExportHeaderMapping;

public interface ExportHeaderMappingRepository extends JpaRepository<ExportHeaderMapping, Long> {
  
  ExportHeaderMapping findByExportType(String exportType);

}
