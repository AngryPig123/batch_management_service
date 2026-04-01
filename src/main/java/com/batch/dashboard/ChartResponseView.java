package com.batch.dashboard;

import java.util.List;

public record ChartResponseView(
        String jobName,
        ChartRangeType rangeType,
        String title,
        List<String> labels,
        List<ChartDatasetView> datasets,
        ChartSummaryView summary
) {
}
