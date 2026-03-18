package com.mercedesbenz.om.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mercedesbenz.om.common.entity.NstMapping;

import jakarta.transaction.Transactional;

public interface NstMappingRepository extends JpaRepository<NstMapping, Long> {

	List<NstMapping> findAllByBrandIdOrderById(Long brand_id);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM order_management.nst_mapping nm WHERE nm.id IN :ids ", nativeQuery = true)
	void deleteByIds(@Param("ids") List<Long> ids);

	@Query(value = "select count(*) from order_management.nst_mapping nm "
			+ "where nm.brand_id = :brandId and nm.dummy_nst = :dummyNst and nm.real_nst = :realNst and nm.baumuster = :baumuster", nativeQuery = true)
	Long countAllByBaumusterAndRealAndDummyNst(@Param("dummyNst") String dummyNst, @Param("realNst") String realNst, @Param("baumuster") String baumuster,
			@Param("brandId") long brandId);

	@Query(value = "select count(*) from order_management.nst_mapping nm "
			+ "where nm.brand_id = :brandId and nm.dummy_nst = :dummyNst and nm.real_nst = :realNst and nm.baumuster = :baumuster and nm.id NOT IN (:id)", nativeQuery = true)
	Long countAllByBaumusterAndRealAndDummyNstAndIdNotIn(@Param("dummyNst") String dummyNst, @Param("realNst") String realNst,  @Param("baumuster") String baumuster,
			@Param("brandId") long brandId, @Param("id") Long id);

	@Query(value = "select TRIM(nm.dummy_nst) from order_management.nst_mapping nm " +
			"WHERE nm.brand_id = :brandId and nm.real_nst = :realNst and nm.baumuster = :baumuster", nativeQuery = true)
	List<String> findAllByRealNstAndBaumusterAndBrandId(@Param("realNst")String nst, @Param("baumuster")String baumuster, @Param("brandId") long brandId);
}
