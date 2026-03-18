package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.rpa.property.JobProperty;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class JobNameTest {

  @Test
  void should_checkNumberOfJobNames() {
    // given when
    JobName[] result = JobName.values();
    // then
    assertEquals(6, result.length);
  }

  @ParameterizedTest
  @MethodSource("provideJobNamesWithOrdinalMainQueueTypes")
  void should_getMainJobType(JobName jobName, List<Integer> expected) {
    // given when
    List<Integer> result = jobName.getOrdinalMainQueueTypes();
    // then
    assertEquals(expected, result);

  }

  @ParameterizedTest
  @MethodSource("provideJobNamesWithOrdinalSecondaryQueueTypes")
  void should_getSecondaryJobType(JobName jobName, List<Integer> expected) {
    // given when
    List<Integer> result = jobName.getOrdinalSecondaryQueueTypes();
    // then
    assertEquals(expected, result);

  }

  private static Stream<Arguments> provideJobNamesWithOrdinalSecondaryQueueTypes() {
    return Stream.of(
        Arguments.of(JobName.CREATE_ALPHA, List.of(0, 1, 2, 3, 4)),
        Arguments.of(JobName.CREATE_BETA, List.of()),
        Arguments.of(JobName.AMEND_ALPHA, List.of()),
        Arguments.of(JobName.AMEND_BETA, List.of(0, 1, 2, 3, 4)),
        Arguments.of(JobName.REPLICATE_ALPHA, List.of()),
        Arguments.of(JobName.REPLICATE_BETA, List.of()));
  }

  private static Stream<Arguments> provideJobNamesWithOrdinalMainQueueTypes() {
    return Stream.of(
        Arguments.of(JobName.CREATE_ALPHA, List.of(0)),
        Arguments.of(JobName.CREATE_BETA, List.of(0)),
        Arguments.of(JobName.AMEND_ALPHA, List.of(1, 2)),
        Arguments.of(JobName.AMEND_BETA, List.of(1, 2)),
        Arguments.of(JobName.REPLICATE_ALPHA, List.of(3, 4)),
        Arguments.of(JobName.REPLICATE_BETA, List.of(3, 4)));
  }

  @ParameterizedTest
  @EnumSource(JobName.class)
  void should_IfActive(JobName jobName) {
    // given
    JobProperty jobProperty = mock(JobProperty.class);
    // when
    jobName.isActive(jobProperty);
    // then
    verify(jobProperty).isJobActiveFor(jobName);

  }
}
