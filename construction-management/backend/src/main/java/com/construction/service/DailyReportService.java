package com.construction.service;

import com.construction.dto.DailyReportRequest;
import com.construction.entity.DailyReport;
import com.construction.mapper.DailyReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyReportService {

    private final DailyReportMapper dailyReportMapper;
    private final UserService userService;

    public List<DailyReport> getDailyReportsByProjectId(Long projectId) {
        return dailyReportMapper.findByProjectId(projectId);
    }

    public List<DailyReport> getDailyReportsByProjectIdAndDateRange(Long projectId, LocalDate startDate, LocalDate endDate) {
        return dailyReportMapper.findByProjectIdAndDateRange(projectId, startDate, endDate);
    }

    public DailyReport getDailyReportById(Long id) {
        return dailyReportMapper.findById(id)
                .orElseThrow(() -> new RuntimeException("Daily report not found with id: " + id));
    }

    @Transactional
    public DailyReport createDailyReport(DailyReportRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Long userId = userService.getUserByUsername(username).getId();

        if (dailyReportMapper.findByProjectIdAndReportDate(request.getProjectId(), request.getReportDate()).isPresent()) {
            throw new RuntimeException("Daily report already exists for this date");
        }

        DailyReport dailyReport = DailyReport.builder()
                .projectId(request.getProjectId())
                .reportDate(request.getReportDate())
                .weather(request.getWeather())
                .temperature(request.getTemperature())
                .workContent(request.getWorkContent())
                .workerCount(request.getWorkerCount())
                .workHours(request.getWorkHours())
                .notes(request.getNotes())
                .issues(request.getIssues())
                .status(DailyReport.ReportStatus.valueOf(request.getStatus()))
                .createdBy(userId)
                .build();

        dailyReportMapper.insert(dailyReport);
        return dailyReport;
    }

    @Transactional
    public DailyReport updateDailyReport(Long id, DailyReportRequest request) {
        DailyReport existingReport = getDailyReportById(id);

        existingReport.setReportDate(request.getReportDate());
        existingReport.setWeather(request.getWeather());
        existingReport.setTemperature(request.getTemperature());
        existingReport.setWorkContent(request.getWorkContent());
        existingReport.setWorkerCount(request.getWorkerCount());
        existingReport.setWorkHours(request.getWorkHours());
        existingReport.setNotes(request.getNotes());
        existingReport.setIssues(request.getIssues());
        existingReport.setStatus(DailyReport.ReportStatus.valueOf(request.getStatus()));

        dailyReportMapper.update(existingReport);
        return existingReport;
    }

    @Transactional
    public void approveDailyReport(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Long userId = userService.getUserByUsername(username).getId();

        getDailyReportById(id);
        dailyReportMapper.approve(id, userId);
    }

    @Transactional
    public void deleteDailyReport(Long id) {
        getDailyReportById(id);
        dailyReportMapper.delete(id);
    }
}
