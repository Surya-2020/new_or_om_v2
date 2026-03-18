package com.mercedesbenz.om.common.dto.email;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplateData {
    private String recipient;
    private String bcc;
    private Map<String, Object> data;
    private List<Attachment> attachments;
}

