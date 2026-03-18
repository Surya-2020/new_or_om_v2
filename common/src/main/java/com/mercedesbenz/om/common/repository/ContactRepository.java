package com.mercedesbenz.om.common.repository;

import com.mercedesbenz.om.common.entity.Contact;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContactRepository extends JpaRepository<Contact, Long> {

  List<Contact> findAllByActiveAndBrandIdOrderByCreatedDate(boolean active, long brandId);

  List<Contact> findAllByBrandNameAndActive(String bwfps, boolean active);

  @Query(value = """
      select * from order_management.contact c
      where cast(c.email_recipient_for as text) like '%PDF%'
      and c.active = :active
      """,
      nativeQuery = true)
  List<Contact> findByEmailRecipientForContainingPDFAndActive(@Param("active") boolean active);
  
  @Query(value ="select * from order_management.contact c where c.brand_id IN :brandIds", nativeQuery = true)
  List<Contact> findAllByBrandIdAndActive(@Param("brandIds") Set<Long> brandIds );
  
  @Query(value ="select * from order_management.contact c where c.brand_id IN :brandIds and c.active=true", nativeQuery = true)
  List<Contact> findAllContactsByBrandIdAndActiveTrue(@Param("brandIds") Set<Long> brandIds );
}
