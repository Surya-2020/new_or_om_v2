package com.mercedesbenz.om.internal.scheduler;

import static com.mercedesbenz.om.common.util.OmConstants.BERLIN_TIMEZONE;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import com.mercedesbenz.om.internal.scheduler.process.OrderConfirmationProcessHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class OrderConfirmationScheduler {

	private final OrderConfirmationProcessHelper orderConfirmationProcessHelper;

	@Scheduled(cron = "${om-schedule.order-confirmation-cron}", zone = BERLIN_TIMEZONE)
	public void processOrderConfirmationRequest() {
		log.info("Order confirmation cron job started. Start time: {}", ZonedDateTime.now(ZoneId.of(BERLIN_TIMEZONE)));
		try {
			orderConfirmationProcessHelper.processOrderConfirmation();
		} catch (Exception e) {
			log.error("Unexpected error occured on Order confirmation scheduler. Error stack : {}",
					Arrays.toString(e.getStackTrace()));
		}
		log.info("Order confirmation cron job ended. End time: {}", ZonedDateTime.now(ZoneId.of(BERLIN_TIMEZONE)));
	}
	
	@Scheduled(cron = "${om-schedule.automated-order-confirmation-cron}", zone = BERLIN_TIMEZONE)
	public void processAutomatedOrderConfirmationTrigger() {
		log.info("Automated Order confirmation cron job started. Start time: {}", ZonedDateTime.now(ZoneId.of(BERLIN_TIMEZONE)));
		try {
		orderConfirmationProcessHelper.triggerAutomatedOrderConfirmation();
		} catch (Exception e) {
			log.error("Unexpected error occured on Automated order confirmation scheduler. Error stack : {}",
					Arrays.toString(e.getStackTrace()));
		}
		log.info("Automated Order confirmation cron job ended. End time: {}", ZonedDateTime.now(ZoneId.of(BERLIN_TIMEZONE)));
	}
	

}
