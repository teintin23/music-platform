package com.musicplatform.chart.repository;

import com.musicplatform.chart.entity.Chart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ChartRepository extends JpaRepository<Chart, Integer> {

    Optional<Chart> findTopByChartTypeAndPeriodOrderByGeneratedTimeDesc(
        String chartType,
        String period
    );

    Optional<Chart> findByChartTypeAndPeriodAndGeneratedTime(
        String chartType,
        String period,
        LocalDateTime generatedTime
    );

    Optional<Chart> findTopByChartTypeAndPeriodAndGeneratedTimeLessThanOrderByGeneratedTimeDesc(
        String chartType,
        String period,
        LocalDateTime generatedTime
    );

    Optional<Chart> findTopByOrderByGeneratedTimeDesc();
}
