package com.mercedesbenz.om.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class SentToCesarValidationException extends RuntimeException {

	 private final String message;
}
