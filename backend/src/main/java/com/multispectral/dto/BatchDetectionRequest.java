package com.multispectral.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class BatchDetectionRequest {
    
    @NotNull(message = "RGB images are required")
    private List<MultipartFile> rgbImages;
    
    @NotNull(message = "TIR images are required")
    private List<MultipartFile> tirImages;
    
    @NotBlank(message = "Model name is required")
    private String modelName;
    
    // Store folder paths for result lookup
    private String rgbFolderPath;
    private String tirFolderPath;
    
    public BatchDetectionRequest() {}
    
    public List<MultipartFile> getRgbImages() {
        return rgbImages;
    }
    
    public void setRgbImages(List<MultipartFile> rgbImages) {
        this.rgbImages = rgbImages;
    }
    
    public List<MultipartFile> getTirImages() {
        return tirImages;
    }
    
    public void setTirImages(List<MultipartFile> tirImages) {
        this.tirImages = tirImages;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    
    public String getRgbFolderPath() {
        return rgbFolderPath;
    }
    
    public void setRgbFolderPath(String rgbFolderPath) {
        this.rgbFolderPath = rgbFolderPath;
    }
    
    public String getTirFolderPath() {
        return tirFolderPath;
    }
    
    public void setTirFolderPath(String tirFolderPath) {
        this.tirFolderPath = tirFolderPath;
    }
}
