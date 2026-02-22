package com.multispectral.dto;

/**
 * Response for detection history smart report.
 */
public class DetectionReportResponse {

    private String report;

    public DetectionReportResponse() {}

    public DetectionReportResponse(String report) {
        this.report = report;
    }

    public String getReport() {
        return report;
    }

    public void setReport(String report) {
        this.report = report;
    }
}
