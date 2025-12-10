package com.construction.mapper;

import com.construction.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TaskMapper {

    Optional<Task> findById(@Param("id") Long id);

    List<Task> findByProjectId(@Param("projectId") Long projectId);

    List<Task> findByParentTaskId(@Param("parentTaskId") Long parentTaskId);

    List<Task> findRootTasksByProjectId(@Param("projectId") Long projectId);

    void insert(Task task);

    void update(Task task);

    void updateProgress(@Param("id") Long id, @Param("progressRate") Integer progressRate);

    void delete(@Param("id") Long id);

    int countByProjectId(@Param("projectId") Long projectId);
}
