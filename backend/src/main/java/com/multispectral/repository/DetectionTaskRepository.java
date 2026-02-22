package com.multispectral.repository;

import com.multispectral.entity.DetectionTask;
import com.multispectral.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetectionTaskRepository extends JpaRepository<DetectionTask, Long> {
    List<DetectionTask> findByUserOrderByCreatedAtDesc(User user);
    List<DetectionTask> findAllByOrderByCreatedAtDesc();
    List<DetectionTask> findByUserAndIdInOrderByCreatedAtDesc(User user, List<Long> ids);
}
