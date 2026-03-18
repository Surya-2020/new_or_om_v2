package com.mercedesbenz.om.common.dto.abh;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.ZonedDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AbhDocuments {

    @JsonProperty("id")
    private int id;

    @JsonProperty("description")
    private String description;

    @JsonProperty("date")
    private ZonedDateTime date;

    @JsonProperty("filename")
    private String filename;

    @JsonProperty("mimetype")
    private String mimetype;

    @JsonProperty("apiUrl")
    private String apiUrl;
}
