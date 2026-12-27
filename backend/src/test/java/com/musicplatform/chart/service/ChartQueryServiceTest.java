package com.musicplatform.chart.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.chart.repository.ChartQueryRepository;
import com.musicplatform.chart.repository.ChartRepository;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.user.api.UserQueryApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChartQueryServiceTest {

    @Mock
    private ChartRepository chartRepository;

    @Mock
    private ChartQueryRepository chartQueryRepository;

    @Mock
    private CatalogQueryApi catalogQueryApi;

    @Mock
    private UserQueryApi userQueryApi;

    @InjectMocks
    private ChartQueryService chartQueryService;

    @Test
    void getChart_noChart_throwsNotFound() {
        when(chartRepository.findTopByChartTypeAndPeriodOrderByGeneratedTimeDesc("song", "last_7_days"))
            .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
            ApiException.class,
            () -> chartQueryService.getChart("song", "last_7_days")
        );

        assertEquals(ErrorCode.NOT_FOUND, exception.getCode());
    }

    @Test
    void getChart_invalidType_throwsValidationFailed() {
        ApiException exception = assertThrows(
            ApiException.class,
            () -> chartQueryService.getChart("invalid_type", "last_7_days")
        );

        assertEquals(ErrorCode.VALIDATION_FAILED, exception.getCode());
    }

    @Test
    void getChart_invalidPeriod_throwsValidationFailed() {
        ApiException exception = assertThrows(
            ApiException.class,
            () -> chartQueryService.getChart("song", "invalid_period")
        );

        assertEquals(ErrorCode.VALIDATION_FAILED, exception.getCode());
    }

    @Test
    void movement_rule24_newEntry() {
        assertEquals("new", ChartQueryService.movement(null, 1));
    }

    @Test
    void movement_rule24_moveUp() {
        assertEquals("up", ChartQueryService.movement(7, 3));
    }

    @Test
    void movement_rule24_moveDown() {
        assertEquals("down", ChartQueryService.movement(3, 7));
    }

    @Test
    void movement_rule24_samePosition() {
        assertEquals("same", ChartQueryService.movement(5, 5));
    }

    @Test
    void getLatest_noCharts_returnsNullGeneratedTime() {
        when(chartRepository.findTopByOrderByGeneratedTimeDesc())
            .thenReturn(Optional.empty());

        assertNull(chartQueryService.getLatest().generatedTime());
    }
}
