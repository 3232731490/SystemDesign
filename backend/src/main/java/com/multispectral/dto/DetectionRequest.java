package com.multispectral.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class DetectionRequest {
    
    @NotNull(message = "IR image is required")
    private MultipartFile irImage;
    
    @NotNull(message = "VIS image is required")
    private MultipartFile visImage;
    
    @NotBlank(message = "Model name is required")
    private String modelName;
    
    public DetectionRequest() {}
    
    public MultipartFile getIrImage() {
        return irImage;
    }
    
    public void setIrImage(MultipartFile irImage) {
        this.irImage = irImage;
    }
    
    public MultipartFile getVisImage() {
        return visImage;
    }
    
    public void setVisImage(MultipartFile visImage) {
        this.visImage = visImage;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
