package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.SystemStatusDto;
import com.mercedesbenz.om.common.entity.SystemStatus;
import com.mercedesbenz.om.common.repository.SystemStatusRepository;
import com.mercedesbenz.om.common.service.impl.SystemStatusServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemStatusServiceTest {
    @Mock
    private SystemStatusRepository systemStatusRepository;
    @Mock
    private Clock clock;
    @InjectMocks
    private SystemStatusServiceImpl systemStatusService;

    static List<SystemStatus> systemStatusEntries() {
        return List.of(
                new SystemStatus(1L,
                        ZonedDateTime.of(2025, 11, 15, 8, 0, 0, 0, ZoneId.of("UTC")),
                        ZonedDateTime.of(2025, 11, 16, 8, 0, 0, 0, ZoneId.of("UTC")),
                        "Notice Period - 15 to 16", "Down Period - 15 to 16", 72),
                new SystemStatus(2L,
                        ZonedDateTime.of(2025, 11, 17, 8, 0, 0, 0, ZoneId.of("UTC")),
                        ZonedDateTime.of(2025, 11, 18, 8, 0, 0, 0, ZoneId.of("UTC")),
                        "Notice Period - 17 to 18", "Down Period - 17 to 18", 72)

        );
    }
    static List<Object[]> systemStatusScenarios() {
        return List.of(
                new Object[] {
                        ZonedDateTime.of(2025, 11, 12, 0, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", false,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 12, 7, 59,59,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", false,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 12, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", true,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 13, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", true,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 14, 8, 59,59,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", true,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 15, 7, 59,59,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 15 to 16", true,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 15, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(true,"Down Period - 15 to 16", false,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 16, 7, 59,59,0, ZoneId.of("UTC")),
                        new SystemStatusDto(true,"Down Period - 15 to 16", false,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 16, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(true,"Down Period - 15 to 16", false,  "Notice Period - 15 to 16"),
                        systemStatusEntries()
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 16, 8, 0,1,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 17 to 18", true,  "Notice Period - 17 to 18"),
                        List.of(systemStatusEntries().get(1))
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 17, 7, 59,59,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,"Down Period - 17 to 18", true,  "Notice Period - 17 to 18"),
                        List.of(systemStatusEntries().get(1))
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 17, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(true,"Down Period - 17 to 18", false,  "Notice Period - 17 to 18"),
                        List.of(systemStatusEntries().get(1))
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 18, 8, 0,0,0, ZoneId.of("UTC")),
                        new SystemStatusDto(true,"Down Period - 17 to 18", false,  "Notice Period - 17 to 18"),
                        List.of(systemStatusEntries().get(1))
                },
                new Object[] {
                        ZonedDateTime.of(2025, 11, 18, 8, 0,1,0, ZoneId.of("UTC")),
                        new SystemStatusDto(false,null, false,  null),
                        List.of()
                }
        );
    }

    @ParameterizedTest
    @MethodSource("systemStatusScenarios")
    void validateSystemAvailability_shouldReturnSystemDown(ZonedDateTime now, SystemStatusDto expected, List<SystemStatus> systemStatuses) {
        Clock fixedClock = Clock.fixed(now.toInstant(), now.getZone());
        when(clock.instant()).thenReturn(fixedClock.instant());
        when(clock.getZone()).thenReturn(fixedClock.getZone());
        when(systemStatusRepository.findByEndDatetimeGreaterThanEqualOrderByStartDatetimeAsc(now)).thenReturn(systemStatuses);

        SystemStatusDto result = systemStatusService.getCurrentSystemStatus();
        assertEquals(expected.isSystemDown(), result.isSystemDown());
        assertEquals(expected.isSystemDownNotice(), result.isSystemDownNotice());
        assertEquals(expected.getDowntimeMessage(), result.getDowntimeMessage());
        assertEquals(expected.getDowntimePriorMessage(), result.getDowntimePriorMessage());
    }

}
