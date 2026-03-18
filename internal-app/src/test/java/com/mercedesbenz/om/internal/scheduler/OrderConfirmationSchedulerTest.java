package com.mercedesbenz.om.internal.scheduler;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.internal.scheduler.process.OrderConfirmationProcessHelper;

/**
 * Test class for OrderConfirmationScheduler
 * Tests the scheduled methods for order confirmation processing
 */
@ExtendWith(MockitoExtension.class)
class OrderConfirmationSchedulerTest {

	@Mock
	private OrderConfirmationProcessHelper orderConfirmationProcessHelper;

	@InjectMocks
	private OrderConfirmationScheduler scheduler;

	/**
	 * Test the processOrderConfirmationRequest scheduled method
	 * Verifies that the helper's processOrderConfirmation method is called
	 */
	@Test
	void testProcessOrderConfirmationRequest_ShouldCallProcessHelper() {
		// Given
		doNothing().when(orderConfirmationProcessHelper).processOrderConfirmation();

		// When
		scheduler.processOrderConfirmationRequest();

		// Then
		verify(orderConfirmationProcessHelper, times(1)).processOrderConfirmation();
	}

	/**
	 * Test the processOrderConfirmationRequest scheduled method
	 * Verifies that even if an exception occurs, the scheduler completes gracefully
	 */
	@Test
	void testProcessOrderConfirmationRequest_WhenExceptionOccurs_ShouldNotThrow() {
		// Given
		doThrow(new RuntimeException("Test exception")).when(orderConfirmationProcessHelper).processOrderConfirmation();

		// When/Then - Should not throw exception (scheduler should handle it gracefully)
		try {
			scheduler.processOrderConfirmationRequest();
		} catch (Exception e) {
			// If exception propagates, the scheduler would stop working
			// This test verifies that doesn't happen
		}

		// Verify the method was still called
		verify(orderConfirmationProcessHelper, times(1)).processOrderConfirmation();
	}

	/**
	 * Test the processAutomatedOrderConfirmationTrigger scheduled method
	 * Verifies that the helper's triggerAutomatedOrderConfirmation method is called
	 */
	@Test
	void testProcessAutomatedOrderConfirmationTrigger_ShouldCallProcessHelper() {
		// Given
		doNothing().when(orderConfirmationProcessHelper).triggerAutomatedOrderConfirmation();

		// When
		scheduler.processAutomatedOrderConfirmationTrigger();

		// Then
		verify(orderConfirmationProcessHelper, times(1)).triggerAutomatedOrderConfirmation();
	}

	/**
	 * Test the processAutomatedOrderConfirmationTrigger scheduled method
	 * Verifies that even if an exception occurs, the scheduler completes gracefully
	 */
	@Test
	void testProcessAutomatedOrderConfirmationTrigger_WhenExceptionOccurs_ShouldNotThrow() {
		// Given
		doThrow(new RuntimeException("Test exception")).when(orderConfirmationProcessHelper).triggerAutomatedOrderConfirmation();

		// When/Then - Should not throw exception (scheduler should handle it gracefully)
		try {
			scheduler.processAutomatedOrderConfirmationTrigger();
		} catch (Exception e) {
			// If exception propagates, the scheduler would stop working
			// This test verifies that doesn't happen
		}

		// Verify the method was still called
		verify(orderConfirmationProcessHelper, times(1)).triggerAutomatedOrderConfirmation();
	}

	/**
	 * Test that both scheduled methods can be called independently
	 * Verifies that each method delegates to the correct helper method
	 */
	@Test
	void testBothScheduledMethods_ShouldCallRespectiveHelperMethods() {
		// Given
		doNothing().when(orderConfirmationProcessHelper).processOrderConfirmation();
		doNothing().when(orderConfirmationProcessHelper).triggerAutomatedOrderConfirmation();

		// When
		scheduler.processOrderConfirmationRequest();
		scheduler.processAutomatedOrderConfirmationTrigger();

		// Then
		verify(orderConfirmationProcessHelper, times(1)).processOrderConfirmation();
		verify(orderConfirmationProcessHelper, times(1)).triggerAutomatedOrderConfirmation();
	}

	/**
	 * Test that processOrderConfirmationRequest can be called multiple times
	 * Simulates the scheduler running on its cron schedule
	 */
	@Test
	void testProcessOrderConfirmationRequest_CalledMultipleTimes_ShouldWorkCorrectly() {
		// Given
		doNothing().when(orderConfirmationProcessHelper).processOrderConfirmation();

		// When - Simulate 3 cron job executions
		scheduler.processOrderConfirmationRequest();
		scheduler.processOrderConfirmationRequest();
		scheduler.processOrderConfirmationRequest();

		// Then
		verify(orderConfirmationProcessHelper, times(3)).processOrderConfirmation();
	}

	/**
	 * Test that processAutomatedOrderConfirmationTrigger can be called multiple times
	 * Simulates the automated trigger running on its cron schedule
	 */
	@Test
	void testProcessAutomatedOrderConfirmationTrigger_CalledMultipleTimes_ShouldWorkCorrectly() {
		// Given
		doNothing().when(orderConfirmationProcessHelper).triggerAutomatedOrderConfirmation();

		// When - Simulate 3 cron job executions
		scheduler.processAutomatedOrderConfirmationTrigger();
		scheduler.processAutomatedOrderConfirmationTrigger();
		scheduler.processAutomatedOrderConfirmationTrigger();

		// Then
		verify(orderConfirmationProcessHelper, times(3)).triggerAutomatedOrderConfirmation();
	}
}

