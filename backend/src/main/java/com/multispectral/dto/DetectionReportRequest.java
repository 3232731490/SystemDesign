package com.multispectral.dto;

import java.util.List;

/**
 * Request for generating AI report from detection history.
 * If taskIds is null or empty, backend uses recent tasks for the current user.
 */
public class DetectionReportRequest {

    /** Optional: specific task IDs. If empty, recent tasks are used. */
    private List<Long> taskIds;

    public List<Long> getTaskIds() {
        return taskIds;
    }

    public void setTaskIds(List<Long> taskIds) {
        this.taskIds = taskIds;
    }
}
