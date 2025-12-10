package com.construction.mapper;

import com.construction.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface UserMapper {

    Optional<User> findById(@Param("id") Long id);

    Optional<User> findByUsername(@Param("username") String username);

    Optional<User> findByEmail(@Param("email") String email);

    List<User> findAll();

    List<User> findByRole(@Param("role") String role);

    void insert(User user);

    void update(User user);

    void delete(@Param("id") Long id);

    int count();
}
