package com.batch.web;

import com.batch.dashboard.ChartRangeType;
import com.batch.dashboard.DashboardChartService;
import com.batch.dashboard.DashboardQueryService;
import com.batch.execution.ExecutionControlService;
import com.batch.execution.ExecutionQueryService;
import com.batch.execution.JobLaunchForm;
import com.batch.execution.JobLaunchValidationException;
import com.batch.job.JobCatalogService;
import com.batch.job.JobParameterType;
import com.batch.schedule.BatchScheduleForm;
import com.batch.schedule.ScheduleOption;
import com.batch.schedule.ScheduleService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
public class ViewJobController {

    private final DashboardQueryService dashboardQueryService;
    private final DashboardChartService dashboardChartService;
    private final JobCatalogService jobCatalogService;
    private final ExecutionQueryService executionQueryService;
    private final ScheduleService scheduleService;
    private final ExecutionControlService executionControlService;

    public ViewJobController(DashboardQueryService dashboardQueryService,
                             DashboardChartService dashboardChartService,
                             JobCatalogService jobCatalogService,
                             ExecutionQueryService executionQueryService,
                             ScheduleService scheduleService,
                             ExecutionControlService executionControlService) {
        this.dashboardQueryService = dashboardQueryService;
        this.dashboardChartService = dashboardChartService;
        this.jobCatalogService = jobCatalogService;
        this.executionQueryService = executionQueryService;
        this.scheduleService = scheduleService;
        this.executionControlService = executionControlService;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String group,
                            Model model) {
        var jobs = jobCatalogService.getJobSummaries(keyword, status, group);
        var dashboard = dashboardQueryService.getSummary(jobs);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("jobs", jobs);
        String defaultJob = dashboard.jobCards().isEmpty() ? "sampleJob" : dashboard.jobCards().get(0).jobName();
        model.addAttribute("defaultChart", dashboardChartService.getExecutionChart(defaultJob, ChartRangeType.DAY, 7, null));
        model.addAttribute("defaultRangeType", ChartRangeType.DAY);
        model.addAttribute("defaultRangeSize", 7);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("group", group);
        return "dashboard/index";
    }

    @GetMapping("/jobs")
    public String jobs(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String group,
                       Model model) {
        model.addAttribute("jobs", jobCatalogService.getJobSummaries(keyword, status, group));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("group", group);
        return "jobs/list";
    }

    @GetMapping("/jobs/{jobName}")
    public String jobDetail(@PathVariable String jobName,
                            @RequestParam(defaultValue = "false") boolean loadPreviousParameters,
                            Model model) {
        JobLaunchForm form = loadPreviousParameters
                ? executionQueryService.buildLaunchFormFromLatestExecution(jobName)
                : new JobLaunchForm();
        populateJobDetailModel(jobName, model, form, Map.of());
        model.addAttribute("loadPreviousParameters", loadPreviousParameters);
        return "jobs/detail";
    }

    @PostMapping("/jobs/{jobName}/schedule")
    public String updateSchedule(@PathVariable String jobName,
                                 @Valid @ModelAttribute("scheduleForm") BatchScheduleForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateJobDetailModel(jobName, form, model, new JobLaunchForm(), Map.of());
            return "jobs/detail";
        }
        try {
            scheduleService.save(jobName, form, "web");
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("schedule.invalid", ex.getMessage());
            populateJobDetailModel(jobName, form, model, new JobLaunchForm(), Map.of());
            return "jobs/detail";
        }
        redirectAttributes.addFlashAttribute("message", "스케줄이 저장되었습니다.");
        return "redirect:/jobs/" + jobName;
    }

    @PostMapping("/jobs/{jobName}/run")
    public String run(@PathVariable String jobName,
                      @ModelAttribute("launchForm") JobLaunchForm form,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        try {
            Long executionId = executionControlService.launch(jobName, form.getParams());
            redirectAttributes.addFlashAttribute("message", "실행이 요청되었습니다. executionId=" + executionId);
            return "redirect:/jobs/" + jobName;
        } catch (JobLaunchValidationException ex) {
            populateJobDetailModel(jobName, model, form, ex.getFieldErrors());
            return "jobs/detail";
        }
    }

    @PostMapping("/jobs/{jobName}/rerun")
    public String rerun(@PathVariable String jobName, RedirectAttributes redirectAttributes) {
        Long executionId = executionControlService.rerun(jobName);
        redirectAttributes.addFlashAttribute("message", "재실행이 요청되었습니다. executionId=" + executionId);
        return "redirect:/jobs/" + jobName;
    }

    @PostMapping("/executions/{executionId}/restart")
    public String restart(@PathVariable Long executionId, RedirectAttributes redirectAttributes) {
        Long restartedExecutionId = executionControlService.restart(executionId);
        redirectAttributes.addFlashAttribute("message", "재시작이 요청되었습니다. executionId=" + restartedExecutionId);
        return "redirect:/executions/" + executionId;
    }

    @PostMapping("/executions/{executionId}/stop")
    public String stop(@PathVariable Long executionId, RedirectAttributes redirectAttributes) {
        executionControlService.stop(executionId);
        redirectAttributes.addFlashAttribute("message", "중단 요청이 접수되었습니다.");
        return "redirect:/executions/" + executionId;
    }

    @GetMapping("/executions/{executionId}")
    public String executionDetail(@PathVariable Long executionId, Model model) {
        model.addAttribute("execution", executionQueryService.getExecution(executionId));
        return "executions/detail";
    }

    private void populateJobDetailModel(String jobName,
                                        BatchScheduleForm scheduleForm,
                                        Model model,
                                        JobLaunchForm launchForm,
                                        Map<String, String> launchErrors) {
        model.addAttribute("job", jobCatalogService.getJob(jobName));
        model.addAttribute("schedule", scheduleService.getSchedule(jobName));
        model.addAttribute("schedules", scheduleService.getSchedules(jobName));
        model.addAttribute("scheduleForm", scheduleForm);
        model.addAttribute("schedulePreview", scheduleService.preview(scheduleForm));
        model.addAttribute("scheduleOptions", ScheduleOption.values());
        model.addAttribute("executions", executionQueryService.findExecutions(jobName, 20));
        model.addAttribute("launchForm", initializeLaunchForm(jobName, launchForm));
        model.addAttribute("launchErrors", launchErrors);
    }

    private void populateJobDetailModel(String jobName,
                                        Model model,
                                        JobLaunchForm launchForm,
                                        Map<String, String> launchErrors) {
        populateJobDetailModel(jobName, scheduleService.toForm(scheduleService.getSchedule(jobName)), model, launchForm, launchErrors);
    }

    private JobLaunchForm initializeLaunchForm(String jobName, JobLaunchForm launchForm) {
        if (launchForm.getParams() == null) {
            launchForm.setParams(new LinkedHashMap<>());
        }
        jobCatalogService.getJob(jobName).parameters().forEach(parameter ->
                launchForm.getParams().putIfAbsent(parameter.key(),
                        !parameter.defaultValue().isBlank() ? parameter.defaultValue() : (parameter.type() == JobParameterType.BOOLEAN ? "false" : "")));
        return launchForm;
    }
}
