package com.mercedesbenz.om.common.exception;

import static com.mercedesbenz.om.common.util.OmConstants.DD_MM_YYYY_DTF;

import java.time.LocalDate;

import com.mercedesbenz.om.common.util.LogUtil;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@AllArgsConstructor
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RequestedDeliveryDateValidationException extends RuntimeException {

  private final String message;

  public RequestedDeliveryDateValidationException(LocalDate earliestRequestedDeliveryDate,
      LocalDate portfolioValidTo) {
    LogUtil.logEnd();
    this.message = String.format(
        "Requested Deliv. Date should be within %s - %s",
        DD_MM_YYYY_DTF.format(earliestRequestedDeliveryDate),
        DD_MM_YYYY_DTF.format(portfolioValidTo)
    );
  }
}

