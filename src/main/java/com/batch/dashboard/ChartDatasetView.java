package com.batch.dashboard;

import java.util.List;

public record ChartDatasetView(
        String label,
        List<Long> data,
        String backgroundColor,
        String borderColor
) {
}
