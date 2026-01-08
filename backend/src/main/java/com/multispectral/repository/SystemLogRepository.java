package com.multispectral.repository;

import com.multispectral.entity.SystemLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    List<SystemLog> findByTypeOrderByCreatedAtDesc(SystemLog.LogType type);
    List<SystemLog> findByLevelOrderByCreatedAtDesc(SystemLog.LogLevel level);
    List<SystemLog> findAllByOrderByCreatedAtDesc();
}
