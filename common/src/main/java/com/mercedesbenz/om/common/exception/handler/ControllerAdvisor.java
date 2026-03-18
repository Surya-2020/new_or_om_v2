package com.mercedesbenz.om.common.exception.handler;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.mercedesbenz.om.common.exception.*;
import com.mercedesbenz.om.common.util.OmConstants;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;


@Slf4j
@RestControllerAdvice
@AllArgsConstructor
@Hidden
public class ControllerAdvisor {

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            HttpClientErrorException.class,
            HttpClientErrorException.NotFound.class,
            OrderValidationException.class,
            ValidationException.class})
    public ResponseEntity<Object> handleClientErrorException(
            Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.BAD_REQUEST)
                        .message(ex.getLocalizedMessage())
                        .build());
    }

    @ExceptionHandler({RmhOrderValidationException.class})
    public ResponseEntity<Object> handleInvalidRmhOrderException(
            RmhOrderValidationException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(FailedRmhOrder.builder()
                        .title(ex.getMessage())
                        .detail(OmConstants.VALIDATION_FAILED)
                        .status(HttpStatus.BAD_REQUEST.toString())
                        .type(OmConstants.VALIDATION_ERROR)
                        .build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(error.getField() + ": " + error.getDefaultMessage());
        }
        for (ObjectError error : ex.getBindingResult().getGlobalErrors()) {
            errors.add(error.getObjectName() + ": " + error.getDefaultMessage());
        }
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(String.join(";  ", errors));
    }

    @ExceptionHandler({
            ConfigurationNotFoundException.class,
            HttpServerErrorException.class,
            NullPointerException.class})
    public ResponseEntity<Object> handleInternalErrorException(Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .message(OmConstants.FAILED_TO_LOAD_CONFIGURATION)
                        .build());
    }

    @ExceptionHandler({
            BuildabilityCheckException.class,
            PortfolioValidationException.class,
            PortfolioHiddenValidationException.class,
            PortfolioNotBuildableValidationException.class,
            PortfolioNotActiveValidationException.class,
            RequestedDeliveryDateValidationException.class,
            ChangeRequestedDeliveryDateValidationException.class,
            ColourCodeNotFoundValidationException.class,
            InvalidCodeFormatValidationException.class,
            DuplicateCodeValidationException.class,
            MissingMandatoryCodeValidationException.class,
            PresentInvalidCodeValidationException.class,
            ConflictedCodeValidationException.class,
            RemovedAddedCodeValidationException.class,
            PriceInformationValidationException.class,
            SentToCesarValidationException.class,
            CesarMandatoryFieldException.class,
            IncompleteCustomerInfoException.class,
            BulkOrderFileException.class
    })
    public ResponseEntity<Object> handleBuildabilityCheckException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.BAD_REQUEST)
                        .message(ex.getMessage())
                        .build()
                );
    }

  @ExceptionHandler({
      SendToAfabValidationException.class,
  })
  public ResponseEntity<Object> handleSendToAfabValidationException(RuntimeException ex) {
    log.error(ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                         .body(ApiError.builder()
                                       .timestamp(LocalDateTime.now())
                                       .status(HttpStatus.BAD_REQUEST)
                                       .message(ex.getMessage())
                                       .build()
                         );
  }

  @ExceptionHandler({RmhBuildabilityCheckException.class})
  public ResponseEntity<Object> handleRmhBuildabilityCheckException(RmhBuildabilityCheckException ex) {
    log.error(ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                         .contentType(MediaType.APPLICATION_XML)
                         .body(ApiError.builder()
                                       .timestamp(LocalDateTime.now())
                                       .status(HttpStatus.BAD_REQUEST)
                                       .message(ex.getMessage())
                                       .build()
                         );
  }

    @ExceptionHandler({BwfpsBuildabilityCheckException.class, LiefDatNotBetweenPortfolioValidityException.class})
    public ResponseEntity<Object> handleBwfpsBuildabilityCheckException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_XML)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.OK)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(BwfpsOrderNotBuildableException.class)
    public ResponseEntity<?> handleOrderNotBuildableException(BwfpsOrderNotBuildableException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_XML)
                .body(ex.getBody());
    }

    @ExceptionHandler(UserUnauthorizedException.class)
    public ResponseEntity<Object> handleUserUnauthorizedException(UserUnauthorizedException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.UNAUTHORIZED)
                        .message(ex.getLocalizedMessage())
                        .build());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<String> handleMissingParams(MissingServletRequestParameterException ex) {
        log.error(ex.getMessage(), ex);
        return new ResponseEntity<>("Missing parameter: " + ex.getParameterName(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({RegularBadRequestException.class})
    public ResponseEntity<Object> handleRegularBadRequestException(RegularBadRequestException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.BAD_REQUEST)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler({EntityNotFoundException.class})
    public ResponseEntity<Object> handleEntityNotFoundException(EntityNotFoundException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.NOT_FOUND)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler({DuplicateValueException.class})
    public ResponseEntity<Object> handleDuplicateException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.CONFLICT)
                              .message(ex.getMessage())
                              .build()
                );
    }

  @ExceptionHandler({CustomerInfoNotFoundException.class})
  public ResponseEntity<Object> handleCustomerInfoNotFoundException(RuntimeException ex) {
    log.error(ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                         .body(ApiError.builder()
                                       .timestamp(LocalDateTime.now())
                                       .status(HttpStatus.NOT_FOUND)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(CcsDataNotAvailableException.class)
    public ResponseEntity<Object> handleCcsDataNotAvailableException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.NOT_FOUND)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleRuntimeExceptions(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(BulkOrderNotExistsException.class)
    public ResponseEntity<Object> handleBulkOrderNotExistsException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.NOT_FOUND)
                        .message(ex.getMessage())
                        .build()
                );
    }

    @ExceptionHandler(ResponseNotFoundException.class)
    public ResponseEntity<Object> handleDelasResponseNotFound(ResponseNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
    
    @ExceptionHandler(ResponseForbiddenException.class)
    public ResponseEntity<Object> handleDelasResponseForbidden(ResponseForbiddenException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ex.getMessage());
    }
    
    @ExceptionHandler(ResponseBadRequestException.class)
    public ResponseEntity<Object> handleDelasResponseBadRequest(ResponseBadRequestException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
    
    @ExceptionHandler(ResponseServerErrorException.class)
    public ResponseEntity<Object> handleDelasResponseServerError(ResponseServerErrorException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ex.getMessage());
    }
    
    @ExceptionHandler(GenericException.class)
    public ResponseEntity<Object> handleDelasResponseGenericError(GenericException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .message(ex.getMessage())
                        .build()
          );
    }
    
    
    @ExceptionHandler(OnlineCodeConfigurationNotFoundException.class)
    public ResponseEntity<Object> handleConfigurationNotFound(OnlineCodeConfigurationNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.NOT_FOUND)
                        .message(ex.getMessage())
                        .build()
          );
    }
    
    @ExceptionHandler(CcsBadRequestException.class)
    public ResponseEntity<Object> handleCcsBadRequestException(CcsBadRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.BAD_REQUEST)
                        .message(OmConstants.FAILED_TO_LOAD_CONFIGURATION)
                        .build());

    }
    @ExceptionHandler(SystemDownException.class)
    public ResponseEntity<Object> handleExternalSystemDownException(SystemDownException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiError.builder()
                        .timestamp(LocalDateTime.now())
                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                        .message(ex.getMessage())
                        .build());

    }

}

@Builder
@AllArgsConstructor
class ApiError {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
    private LocalDateTime timestamp;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private HttpStatus status;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private String message;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "error")
class FailedRmhOrder {
    private String title;
    private String detail;
    private String status;
    private String type;
}

