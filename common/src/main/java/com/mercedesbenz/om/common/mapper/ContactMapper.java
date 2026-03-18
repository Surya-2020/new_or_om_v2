package com.mercedesbenz.om.common.mapper;

import com.mercedesbenz.om.common.dto.ContactDto;
import com.mercedesbenz.om.common.dto.ContactOverviewDto;
import com.mercedesbenz.om.common.entity.Contact;
import com.mercedesbenz.om.common.mapper.base.Mappable;
import com.mercedesbenz.om.common.mapper.base.ZonedDateTimeMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(uses = {ZonedDateTimeMapper.class})
public interface ContactMapper extends Mappable<Contact, ContactDto> {

    ContactMapper INSTANCE = Mappers.getMapper(ContactMapper.class);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "emailRecipientFor", source = "emailRecipientFor")
    Contact toModel(ContactDto source);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "emailRecipientFor", source = "emailRecipientFor")
    List<Contact> toModel(List<ContactDto> sources);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "emailRecipientFor", source = "emailRecipientFor")
    ContactDto toDto(Contact source);

    @Mapping(target = "emailRecipientFor", source = "emailRecipientFor")
    ContactOverviewDto toOverview(Contact source);

    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "emailRecipientFor", source = "emailRecipientFor")
    List<ContactDto> toDto(List<Contact> sources);
}
