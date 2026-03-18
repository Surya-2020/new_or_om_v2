package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.stream.Collectors;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class EntityNotFoundException extends RuntimeException {

    public static final String DEFAULT_MSG = "Entity not found";
    public static final String CUSTOM_MSG_WITH_ID = "Entity not found by id %S";
    public static final String CUSTOM_MSG_WITH_NAME = "%s entity not found";

    public EntityNotFoundException() {
        super(DEFAULT_MSG);
    }

    public EntityNotFoundException(String name) {
        super(String.format(CUSTOM_MSG_WITH_NAME, name));
    }

    public EntityNotFoundException(long id) {
        super(String.format(CUSTOM_MSG_WITH_ID, id));
    }

    public EntityNotFoundException(List<Long> ids) {
        super(String.format(CUSTOM_MSG_WITH_ID, ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","))));
    }

    public EntityNotFoundException(String source, long id) {
        super(source + " with id: " + id + " not found");
    }
    
    public EntityNotFoundException(String msg, String value) {
        super(msg + value);
    }
}
