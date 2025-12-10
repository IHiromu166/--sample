package com.construction.mapper;

import com.construction.entity.DailyReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface DailyReportMapper {

    Optional<DailyReport> findById(@Param("id") Long id);

    Optional<DailyReport> findByProjectIdAndReportDate(@Param("projectId") Long projectId, @Param("reportDate") LocalDate reportDate);

    List<DailyReport> findByProjectId(@Param("projectId") Long projectId);

    List<DailyReport> findByProjectIdAndDateRange(@Param("projectId") Long projectId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    List<DailyReport> findByStatus(@Param("status") String status);

    void insert(DailyReport dailyReport);

    void update(DailyReport dailyReport);

    void updateStatus(@Param("id") Long id, @Param("status") String status);

    void approve(@Param("id") Long id, @Param("approvedBy") Long approvedBy);

    void delete(@Param("id") Long id);

    int countByProjectId(@Param("projectId") Long projectId);
}
