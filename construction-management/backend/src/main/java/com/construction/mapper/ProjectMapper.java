package com.construction.mapper;

import com.construction.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ProjectMapper {

    Optional<Project> findById(@Param("id") Long id);

    List<Project> findAll();

    List<Project> findByStatus(@Param("status") String status);

    List<Project> findByCreatedBy(@Param("createdBy") Long createdBy);

    void insert(Project project);

    void update(Project project);

    void delete(@Param("id") Long id);

    int count();
}
