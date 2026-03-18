package com.mercedesbenz.om.common.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mercedesbenz.om.common.entity.FrameContract;
import com.mercedesbenz.om.common.repository.criteria.FrameContractCriteriaRepository;

public interface FrameContractRepository extends JpaRepository<FrameContract, Long>, FrameContractCriteriaRepository {

    Page<FrameContract> findAllByActiveAndBrandId(boolean active, long brandId, Pageable pageable);

    Optional<FrameContract> findTopByActiveAndBrandName(boolean active, String name);
}
