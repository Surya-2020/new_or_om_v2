package com.mercedesbenz.om.common.dto.email;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    private String recipient;
    private String bcc;
    private String subject;
    private String body;
    private List<Attachment> attachments;
    private EmailGroup emailGroup;


    public boolean supportBcc() {
        return StringUtils.isNotBlank(bcc);
    }

    public boolean supportAttachments() {
        return CollectionUtils.isNotEmpty(attachments);
    }
}
