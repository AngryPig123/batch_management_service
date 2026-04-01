package com.batch.dashboard;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    private final DashboardQueryService dashboardQueryService;
    private final DashboardChartService dashboardChartService;

    public DashboardApiController(DashboardQueryService dashboardQueryService,
                                  DashboardChartService dashboardChartService) {
        this.dashboardQueryService = dashboardQueryService;
        this.dashboardChartService = dashboardChartService;
    }

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return dashboardQueryService.getSummary();
    }

    @GetMapping("/charts/executions")
    public ChartResponseView chart(@RequestParam String jobName,
                                   @RequestParam(defaultValue = "DAY") ChartRangeType rangeType,
                                   @RequestParam(required = false) Integer size,
                                   @RequestParam(required = false) Integer year) {
        return dashboardChartService.getExecutionChart(jobName, rangeType, size, year);
    }
}
