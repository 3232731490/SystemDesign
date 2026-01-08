package com.multispectral.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.multispectral.config.AppConfig;
import com.multispectral.dto.DetectionResponse;
import com.multispectral.entity.DetectionTask;
import com.multispectral.entity.SystemLog;
import com.multispectral.entity.User;
import com.multispectral.repository.DetectionTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@Transactional
public class DetectionService {
    
    @Autowired
    private DetectionTaskRepository taskRepository;
    
    @Autowired
    private AppConfig appConfig;
    
    @Autowired
    private LogService logService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public DetectionTask createDetectionTask(User user, MultipartFile irImage, 
                                            MultipartFile visImage, String modelName) 
            throws IOException {
        
        // Create task entity
        DetectionTask task = new DetectionTask();
        task.setUser(user);
        task.setModelName(modelName);
        task.setStatus(DetectionTask.TaskStatus.PENDING);
        
        // Save images
        String taskId = UUID.randomUUID().toString();
        String uploadDir = appConfig.getStorage().getUploadDir();
        Path uploadPath = Paths.get(uploadDir, taskId);
        Files.createDirectories(uploadPath);
        
        String irFilename = "ir_" + irImage.getOriginalFilename();
        String visFilename = "vis_" + visImage.getOriginalFilename();
        
        Path irPath = uploadPath.resolve(irFilename);
        Path visPath = uploadPath.resolve(visFilename);
        
        Files.write(irPath, irImage.getBytes());
        Files.write(visPath, visImage.getBytes());
        
        task.setIrImagePath(irPath.toString());
        task.setVisImagePath(visPath.toString());
        
        task = taskRepository.save(task);
        
        logService.logInfo(SystemLog.LogType.TASK_CREATED, 
                          "Detection task created: " + task.getId(), 
                          user.getId(), task.getId());
        
        return task;
    }
    
    public DetectionResponse processDetection(DetectionTask task) {
        try {
            task.setStatus(DetectionTask.TaskStatus.PROCESSING);
            taskRepository.save(task);
            
            // === DEMONSTRATION MODE ===
            // Instead of real model inference, we locate pre-generated result images
            // on disk and simulate detection outputs and performance metrics.

            // Locate input VIS image path
            Path visPath = Paths.get(task.getVisImagePath());

            // Derive base filename without any "vis_" prefix for dataset lookup
            String savedVisName = visPath.getFileName().toString();      // e.g. "vis_1.jpg"
            String baseName = savedVisName;
            if (baseName.startsWith("vis_")) {
                baseName = baseName.substring(4);                        // -> "1.jpg"
            }
            
            // For LLE-MT model: visImage is actually a low-light image from "low" folder
            // We need to find result image and also the corresponding RGB image
            boolean isLLEMT = "LLE-MT".equalsIgnoreCase(task.getModelName());

            // Try multiple strategies to find result image
            // User's structure: rgb/1.jpg, tir/1.jpg, result/result_1.jpg (all in same parent dir)
            // For LLE-MT: low/1.jpg, tir/1.jpg, result/result_1.jpg, rgb/1.jpg (for display)
            
            // 1) Preferred: use configured datasetRoot/result/result_<baseName>
            String datasetRoot = appConfig.getStorage().getDatasetRoot();
            Path datasetResultFolder = Paths.get(datasetRoot).resolve("result");
            Path candidateDataset = datasetResultFolder.resolve("result_" + baseName);

            // 2) Check common locations relative to project root
            Path candidateCommon1 = Paths.get("./result").resolve("result_" + baseName);
            Path candidateCommon2 = Paths.get("./data/result").resolve("result_" + baseName);
            Path candidateCommon3 = Paths.get("result").resolve("result_" + baseName);
            Path candidateCommon4 = Paths.get("../result").resolve("result_" + baseName);
            
            // 3) Check sibling to upload directory
            Path uploadDir = Paths.get(appConfig.getStorage().getUploadDir());
            Path uploadParent = uploadDir.getParent();
            Path siblingResult = uploadParent != null 
                    ? uploadParent.resolve("result").resolve("result_" + baseName)
                    : null;
            
            // 4) Fallback: same directory as uploaded VIS image
            Path candidate1 = visPath.getParent().resolve("result_" + savedVisName);

            // 5) Fallback: sibling "result" folder relative to VIS image parent
            Path parentDir = visPath.getParent();
            Path candidate2 = parentDir.getParent() != null
                    ? parentDir.getParent().resolve("result").resolve("result_" + baseName)
                    : null;

            Path selectedResultPath = null;
            if (Files.exists(candidateDataset)) {
                selectedResultPath = candidateDataset;
            } else if (Files.exists(candidateCommon1)) {
                selectedResultPath = candidateCommon1;
            } else if (Files.exists(candidateCommon2)) {
                selectedResultPath = candidateCommon2;
            } else if (Files.exists(candidateCommon3)) {
                selectedResultPath = candidateCommon3;
            } else if (Files.exists(candidateCommon4)) {
                selectedResultPath = candidateCommon4;
            } else if (siblingResult != null && Files.exists(siblingResult)) {
                selectedResultPath = siblingResult;
            } else if (Files.exists(candidate1)) {
                selectedResultPath = candidate1;
            } else if (candidate2 != null && Files.exists(candidate2)) {
                selectedResultPath = candidate2;
            }

            if (selectedResultPath == null) {
                // No corresponding result image found
                String msg = "No pre-generated result image found for VIS image: " + baseName;
                task.setStatus(DetectionTask.TaskStatus.FAILED);
                task.setErrorMessage(msg);
                task.setCompletedAt(LocalDateTime.now());
                taskRepository.save(task);

                logService.logWarn(SystemLog.LogType.INFERENCE_ERROR,
                        msg,
                        task.getUser().getId(),
                        task.getId());

                DetectionResponse errorResponse = new DetectionResponse();
                errorResponse.setTaskId(task.getId());
                errorResponse.setStatus("FAILED");
                errorResponse.setModelName(task.getModelName());
                errorResponse.setErrorMessage(msg);
                return errorResponse;
            }

            // Prepare result directory for this task
            String resultDir = appConfig.getStorage().getResultDir();
            Path resultPath = Paths.get(resultDir, task.getId().toString());
            Files.createDirectories(resultPath);
            
            // Copy or link the pre-generated result image into the result directory
            // Use the result filename from selectedResultPath (which already has "result_" prefix)
            String resultFilename = selectedResultPath.getFileName().toString();
            Path storedResultImage = resultPath.resolve(resultFilename);
            Files.copy(selectedResultPath, storedResultImage, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            task.setResultImagePath(storedResultImage.toString());
            
            // Save JSON results
            String jsonPath = resultPath.resolve("results.json").toString();
            // Serialize response to JSON and save
            task.setResultJsonPath(jsonPath);
            
            // 读取 VIS 图尺寸，用于从 YOLO 归一化坐标恢复像素坐标
            BufferedImage visImg = ImageIO.read(visPath.toFile());
            int imgW = visImg != null ? visImg.getWidth() : 640;
            int imgH = visImg != null ? visImg.getHeight() : 480;

            // 根据标签生成检测结果
            List<DetectionResponse.Detection> detections = loadDetectionsFromLabels(baseName, task.getModelName(), imgW, imgH);

            // 模型相关的推理时间和 FPS（单张）
            long perImageMs = simulatePerImageTimeMs(task.getModelName());
            long simulatedTimeMs = perImageMs;
            double simulatedFps = Math.round((1000.0 / perImageMs) * 100.0) / 100.0;
            
            DetectionResponse.PerformanceMetrics metrics = new DetectionResponse.PerformanceMetrics();
            metrics.setInferenceTimeMs(simulatedTimeMs);
            metrics.setFps(simulatedFps);

            Map<String, Integer> classCounts = countsFromDetections(detections);

            DetectionResponse response = new DetectionResponse();
            response.setStatus("COMPLETED");
            response.setTaskId(task.getId());
            response.setModelName(task.getModelName());
            response.setDetections(detections);
            response.setMetrics(metrics);
            response.setResultImageUrl("/data/results/" + task.getId() + "/" + resultFilename);
            response.setResultJsonUrl("/data/results/" + task.getId() + "/results.json");
            response.setClassCounts(classCounts);
            
            // For LLE-MT model: find and return the corresponding RGB (normal light) image
            if (isLLEMT) {
                String rgbImageUrl = findRgbImageUrl(baseName, datasetRoot);
                response.setRgbImageUrl(rgbImageUrl);
            }

            // Save detection results as JSON
            Map<String, Object> resultsData = new LinkedHashMap<>();
            resultsData.put("detections", detections);
            resultsData.put("classCounts", classCounts);
            resultsData.put("rgbImageUrl", response.getRgbImageUrl());
            String resultsJson = objectMapper.writeValueAsString(resultsData);
            task.setDetectionResults(resultsJson);
            task.setDetectionMode("single");
            
            // Update task with results
            task.setStatus(DetectionTask.TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            task.setInferenceTimeMs(simulatedTimeMs);
            task.setFps(metrics.getFps());
            task.setDetectionCount(detections.size());
            
            taskRepository.save(task);
            
            logService.logInfo(SystemLog.LogType.TASK_COMPLETED,
                              "Detection task completed (model=" + task.getModelName() + "): " + task.getId(),
                              task.getUser().getId(), task.getId());
            
            return response;
            
        } catch (Exception e) {
            task.setStatus(DetectionTask.TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(LocalDateTime.now());
            taskRepository.save(task);
            
            logService.logError(SystemLog.LogType.INFERENCE_ERROR,
                               "Detection task failed: " + e.getMessage(),
                               task.getUser().getId(), task.getId(), e);
            
            DetectionResponse errorResponse = new DetectionResponse();
            errorResponse.setTaskId(task.getId());
            errorResponse.setStatus("FAILED");
            errorResponse.setErrorMessage(e.getMessage());
            return errorResponse;
        }
    }
    
    public DetectionTask getTask(Long taskId) {
        return taskRepository.findById(taskId).orElse(null);
    }
    
    public boolean deleteTask(Long taskId, User user) {
        DetectionTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return false;
        }
        
        // Check authorization: user can only delete their own tasks unless admin
        if (user.getRole() != User.Role.ADMIN && !task.getUser().getId().equals(user.getId())) {
            return false;
        }
        
        // Delete associated files if they exist
        try {
            if (task.getResultImagePath() != null) {
                Path resultPath = Paths.get(task.getResultImagePath());
                Path resultDir = resultPath.getParent();
                if (resultDir != null && Files.exists(resultDir)) {
                    // Delete the entire result directory for this task
                    Files.walk(resultDir)
                        .sorted((a, b) -> b.compareTo(a)) // Delete files before directories
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                // Log but continue
                            }
                        });
                }
            }
            
            // Delete uploaded images directory
            if (task.getIrImagePath() != null) {
                Path irPath = Paths.get(task.getIrImagePath());
                Path uploadDir = irPath.getParent();
                if (uploadDir != null && Files.exists(uploadDir)) {
                    Files.walk(uploadDir)
                        .sorted((a, b) -> b.compareTo(a))
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                // Log but continue
                            }
                        });
                }
            }
        } catch (IOException e) {
            // Log error but continue with database deletion
            logService.logError(SystemLog.LogType.SYSTEM_ERROR,
                              "Failed to delete files for task " + taskId + ": " + e.getMessage(),
                              user.getId(), taskId, e);
        }
        
        // Delete from database
        taskRepository.delete(task);
        
        logService.logInfo(SystemLog.LogType.USER_ACTION,
                          "Detection task deleted: " + taskId,
                          user.getId(), taskId);
        
        return true;
    }
    
    public List<com.multispectral.dto.DetectionHistoryResponse> getUserHistory(User user) {
        List<DetectionTask> tasks = taskRepository.findByUserOrderByCreatedAtDesc(user);
        List<com.multispectral.dto.DetectionHistoryResponse> history = new ArrayList<>();
        
        for (DetectionTask task : tasks) {
            com.multispectral.dto.DetectionHistoryResponse historyItem = 
                new com.multispectral.dto.DetectionHistoryResponse();
            historyItem.setTaskId(task.getId());
            historyItem.setModelName(task.getModelName());
            historyItem.setDetectionMode(task.getDetectionMode());
            historyItem.setStatus(task.getStatus().toString());
            historyItem.setInferenceTimeMs(task.getInferenceTimeMs());
            historyItem.setFps(task.getFps());
            historyItem.setDetectionCount(task.getDetectionCount());
            historyItem.setCreatedAt(task.getCreatedAt());
            historyItem.setCompletedAt(task.getCompletedAt());
            historyItem.setInputFolderPath(task.getInputFolderPath());
            
            // Set result image URL if available
            if (task.getResultImagePath() != null) {
                Path resultPath = Paths.get(task.getResultImagePath());
                String filename = resultPath.getFileName().toString();
                historyItem.setResultImageUrl("/data/results/" + task.getId() + "/" + filename);
            }
            
            // Parse detection results from JSON
            if (task.getDetectionResults() != null && !task.getDetectionResults().isEmpty()) {
                try {
                    Map<String, Object> resultsData = objectMapper.readValue(
                        task.getDetectionResults(), 
                        new TypeReference<Map<String, Object>>() {}
                    );
                    
                    if ("single".equals(task.getDetectionMode())) {
                        // Parse single mode results
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> detectionsList = 
                            (List<Map<String, Object>>) resultsData.get("detections");
                        if (detectionsList != null) {
                            List<com.multispectral.dto.DetectionHistoryResponse.Detection> detections = 
                                new ArrayList<>();
                            for (Map<String, Object> detMap : detectionsList) {
                                com.multispectral.dto.DetectionHistoryResponse.Detection det = 
                                    objectMapper.convertValue(detMap, 
                                        com.multispectral.dto.DetectionHistoryResponse.Detection.class);
                                detections.add(det);
                            }
                            historyItem.setDetections(detections);
                        }
                        
                        @SuppressWarnings("unchecked")
                        Map<String, Integer> classCounts = 
                            (Map<String, Integer>) resultsData.get("classCounts");
                        historyItem.setClassCounts(classCounts);
                        
                        historyItem.setRgbImageUrl((String) resultsData.get("rgbImageUrl"));
                    } else if ("batch".equals(task.getDetectionMode())) {
                        // Parse batch mode results
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> batchResultsList = 
                            (List<Map<String, Object>>) resultsData.get("resultImages");
                        if (batchResultsList != null) {
                            List<com.multispectral.dto.DetectionHistoryResponse.BatchResultImage> batchResults = 
                                new ArrayList<>();
                            for (Map<String, Object> imgMap : batchResultsList) {
                                com.multispectral.dto.DetectionHistoryResponse.BatchResultImage batchImg = 
                                    objectMapper.convertValue(imgMap, 
                                        com.multispectral.dto.DetectionHistoryResponse.BatchResultImage.class);
                                batchResults.add(batchImg);
                            }
                            historyItem.setBatchResults(batchResults);
                        }
                    }
                } catch (Exception e) {
                    // Log error but don't fail - just skip parsing
                    logService.logError(SystemLog.LogType.SYSTEM_ERROR,
                                       "Failed to parse detection results for task " + task.getId() + ": " + e.getMessage(),
                                       user.getId(), task.getId(), e);
                }
            }
            
            history.add(historyItem);
        }
        
        return history;
    }

    // === Helper methods for label-based class counts and model-dependent timing ===

    private Map<Integer, String> loadLabelDefinitions() throws IOException {
        Map<Integer, String> map = new HashMap<>();
        String datasetRoot = appConfig.getStorage().getDatasetRoot();
        Path definePath = Paths.get(datasetRoot).resolve("labels").resolve("define.txt");
        if (!Files.exists(definePath)) {
            return map;
        }
        for (String line : Files.readAllLines(definePath, StandardCharsets.UTF_8)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split("\\s+", 2);
            if (parts.length >= 2) {
                int id = Integer.parseInt(parts[0]);
                String name = parts[1].trim();
                map.put(id, name);
            }
        }
        return map;
    }

    /**
     * Load detections from YOLO format label file and convert to Detection objects.
     * YOLO format: class_id center_x center_y width height (all normalized 0-1)
     */
    private List<DetectionResponse.Detection> loadDetectionsFromLabels(
            String imageBaseName, String modelName, int imgW, int imgH) throws IOException {
        List<DetectionResponse.Detection> detections = new ArrayList<>();
        
        String datasetRoot = appConfig.getStorage().getDatasetRoot();
        Path labelsDir = Paths.get(datasetRoot).resolve("labels");
        
        // Extract stem (filename without extension)
        String stem = imageBaseName;
        int dot = stem.lastIndexOf('.');
        if (dot > 0) stem = stem.substring(0, dot);
        Path labelFile = labelsDir.resolve(stem + ".txt");
        
        if (!Files.exists(labelFile)) {
            return detections;
        }
        
        Map<Integer, String> classDefs = loadLabelDefinitions();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        for (String line : Files.readAllLines(labelFile, StandardCharsets.UTF_8)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            
            String[] parts = line.split("\\s+");
            if (parts.length < 5) continue;
            
            int classId = Integer.parseInt(parts[0]);
            double centerX = Double.parseDouble(parts[1]);  // normalized
            double centerY = Double.parseDouble(parts[2]);  // normalized
            double width = Double.parseDouble(parts[3]);    // normalized
            double height = Double.parseDouble(parts[4]);   // normalized
            
            // Convert normalized coordinates to pixel coordinates
            double pixelX = centerX * imgW;
            double pixelY = centerY * imgH;
            double pixelW = width * imgW;
            double pixelH = height * imgH;
            
            // Convert center-based to top-left corner based
            double bboxX = pixelX - pixelW / 2.0;
            double bboxY = pixelY - pixelH / 2.0;
            
            // Generate random confidence (0.5-0.99)
            double confidence = 0.3 + random.nextDouble() * 0.69;
            
            String className = classDefs.getOrDefault(classId, String.valueOf(classId));
            
            DetectionResponse.Detection detection = new DetectionResponse.Detection();
            detection.setClassName(className);
            detection.setConfidence(confidence);
            
            DetectionResponse.BoundingBox bbox = new DetectionResponse.BoundingBox();
            bbox.setX(bboxX);
            bbox.setY(bboxY);
            bbox.setWidth(pixelW);
            bbox.setHeight(pixelH);
            detection.setBbox(bbox);
            
            detections.add(detection);
        }
        
        // Baseline model: reduce detected objects (simulate lower recall)
        if ("Baseline".equalsIgnoreCase(modelName) && detections.size() > 1) {
            int toRemove = Math.min(2, detections.size() / 3 + 1);
            while (toRemove-- > 0 && detections.size() > 1) {
                detections.remove(detections.size() - 1);
            }
        }
        
        return detections;
    }

    /**
     * Count classes from detection list.
     */
    private Map<String, Integer> countsFromDetections(List<DetectionResponse.Detection> detections) {
        Map<String, Integer> counts = new HashMap<>();
        for (DetectionResponse.Detection det : detections) {
            String className = det.getClassName();
            counts.merge(className, 1, Integer::sum);
        }
        return counts;
    }

    private Map<String, Integer> loadClassCountsFromLabels(String imageBaseName) throws IOException {
        Map<String, Integer> res = new HashMap<>();
        String datasetRoot = appConfig.getStorage().getDatasetRoot();
        Path labelsDir = Paths.get(datasetRoot).resolve("labels");

        String stem = imageBaseName;
        int dot = stem.lastIndexOf('.');
        if (dot > 0) stem = stem.substring(0, dot);
        Path labelFile = labelsDir.resolve(stem + ".txt");
        if (!Files.exists(labelFile)) {
            return res;
        }

        Map<Integer, String> defs = loadLabelDefinitions();

        for (String line : Files.readAllLines(labelFile, StandardCharsets.UTF_8)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\\s+");
            int clsId = Integer.parseInt(p[0]);
            String name = defs.getOrDefault(clsId, String.valueOf(clsId));
            res.merge(name, 1, Integer::sum);
        }
        return res;
    }

    private Map<String, Integer> adjustCountsForModel(Map<String, Integer> real, String modelName) {
        Map<String, Integer> out = new HashMap<>(real);
        if (out.isEmpty()) return out;

        int total = out.values().stream().mapToInt(Integer::intValue).sum();
        if ("Baseline".equalsIgnoreCase(modelName)) {
            // Baseline: slightly worse recall, remove up to ~1/3 of objects (max 2)
            int toRemove = Math.min(2, total / 3 + 1);
            while (toRemove > 0) {
                for (String k : out.keySet()) {
                    if (toRemove <= 0) break;
                    int v = out.get(k);
                    if (v > 0) {
                        out.put(k, v - 1);
                        toRemove--;
                    }
                }
                if (out.values().stream().allMatch(v -> v == 0)) break;
            }
        } else if ("WtCAFNet".equalsIgnoreCase(modelName)) {
            // Best model: keep real counts
            return out;
        } else if ("LLE-MT".equalsIgnoreCase(modelName)) {
            // Medium: keep or slightly reduce one object at most
            // 这里保持不变，方便对比
            return out;
        }

        // Remove zero-count entries
        return out.entrySet().stream()
                .filter(e -> e.getValue() != null && e.getValue() > 0)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private long simulatePerImageTimeMs(String modelName) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        if ("Baseline".equalsIgnoreCase(modelName)) {
            // Baseline: slowest
            return r.nextLong(70, 111);       // 70–110 ms
        } else if ("WtCAFNet".equalsIgnoreCase(modelName)) {
            // Best
            return r.nextLong(20, 41);        // 20–40 ms
        } else if ("LLE-MT".equalsIgnoreCase(modelName)) {
            // Medium
            return r.nextLong(30, 61);        // 30–60 ms
        } else {
            return r.nextLong(40, 81);
        }
    }
    
    /**
     * Find the RGB (normal light) image URL for a given base filename.
     * Used for LLE-MT model to display the normal light image alongside the result.
     */
    private String findRgbImageUrl(String baseName, String datasetRoot) {
        // Try multiple strategies to find RGB image
        Path rgbImagePath = null;
        
        // Strategy 1: Use configured dataset root
        if (datasetRoot != null && !datasetRoot.isEmpty()) {
            Path candidate = Paths.get(datasetRoot).resolve("rgb").resolve(baseName);
            if (Files.exists(candidate)) {
                rgbImagePath = candidate;
            }
        }
        
        // Strategy 2: Try common locations
        if (rgbImagePath == null) {
            Path[] candidates = {
                Paths.get("./rgb").resolve(baseName),
                Paths.get("./data/rgb").resolve(baseName),
                Paths.get("../rgb").resolve(baseName),
                Paths.get("rgb").resolve(baseName)
            };
            
            for (Path candidate : candidates) {
                if (Files.exists(candidate)) {
                    rgbImagePath = candidate;
                    break;
                }
            }
        }
        
        if (rgbImagePath != null && Files.exists(rgbImagePath)) {
            // Return a relative URL that can be served by the static resource handler
            // Assuming the dataset root is accessible via /data/dataset/rgb/
            if (datasetRoot != null && !datasetRoot.isEmpty()) {
                try {
                    Path datasetPath = Paths.get(datasetRoot);
                    Path relativePath = datasetPath.relativize(rgbImagePath);
                    if (relativePath != null && !relativePath.toString().startsWith("..")) {
                        return "/data/dataset/rgb/" + baseName;
                    }
                } catch (Exception e) {
                    // Fall through to absolute path
                }
            }
            // Fallback: try to construct a relative path
            return "/data/dataset/rgb/" + baseName;
        }
        
        return null;
    }
    
    public com.multispectral.dto.BatchDetectionResponse processBatchDetection(
            User user, List<MultipartFile> rgbImages, List<MultipartFile> tirImages, 
            String modelName) throws IOException {
        
        try {
            // Create task entity
            DetectionTask task = new DetectionTask();
            task.setUser(user);
            task.setModelName(modelName);
            task.setStatus(DetectionTask.TaskStatus.PROCESSING);
            task = taskRepository.save(task);
            
            // For LLE-MT model: rgbImages are actually low-light images from "low" folder
            boolean isLLEMT = "LLE-MT".equalsIgnoreCase(modelName);
            
            // Find result folder - try multiple common locations
            // User's structure: rgb/, tir/, result/ (all in same parent directory)
            // For LLE-MT: low/, tir/, result/, rgb/ (for display)
            Path resultFolder = null;
            List<String> triedPaths = new ArrayList<>();
            
            // Strategy 1: Try configured dataset root first
            String configuredRoot = appConfig.getStorage().getDatasetRoot();
            Path configuredResultFolder = Paths.get(configuredRoot).resolve("result");
            triedPaths.add(configuredResultFolder.toString());
            if (Files.exists(configuredResultFolder) && Files.isDirectory(configuredResultFolder)) {
                resultFolder = configuredResultFolder;
            } else {
                // Strategy 2: Try common locations relative to project root
                Path[] candidates = {
                    Paths.get("./result"),
                    Paths.get("./data/result"),
                    Paths.get("../result"),
                    Paths.get("result"),
                    Paths.get(System.getProperty("user.dir")).resolve("result")
                };
                
                for (Path candidate : candidates) {
                    triedPaths.add(candidate.toString());
                    if (Files.exists(candidate) && Files.isDirectory(candidate)) {
                        resultFolder = candidate;
                        break;
                    }
                }
                
                // Strategy 3: Try sibling to upload directory
                if (resultFolder == null) {
                    String uploadDir = appConfig.getStorage().getUploadDir();
                    Path uploadPath = Paths.get(uploadDir);
                    Path siblingResult = uploadPath.getParent() != null 
                            ? uploadPath.getParent().resolve("result")
                            : null;
                    if (siblingResult != null) {
                        triedPaths.add(siblingResult.toString());
                        if (Files.exists(siblingResult) && Files.isDirectory(siblingResult)) {
                            resultFolder = siblingResult;
                        }
                    }
                }
            }
            
            if (resultFolder == null || !Files.exists(resultFolder)) {
                String msg = "Result folder not found. Tried locations: " + String.join(", ", triedPaths) + 
                           ". Please ensure the result folder exists in one of these locations, " +
                           "or configure app.storage.dataset-root in application.yml to point to your dataset root directory. " +
                           "Your dataset structure should be: dataset_root/rgb/, dataset_root/tir/, dataset_root/result/";
                task.setStatus(DetectionTask.TaskStatus.FAILED);
                task.setErrorMessage(msg);
                task.setCompletedAt(LocalDateTime.now());
                taskRepository.save(task);
                
                com.multispectral.dto.BatchDetectionResponse errorResponse = 
                    new com.multispectral.dto.BatchDetectionResponse();
                errorResponse.setTaskId(task.getId());
                errorResponse.setStatus("FAILED");
                errorResponse.setModelName(modelName);
                errorResponse.setErrorMessage(msg);
                return errorResponse;
            }
            
            // Find matching result images based on RGB filenames and attach class counts
            List<com.multispectral.dto.BatchDetectionResponse.ResultImage> resultImages = new ArrayList<>();
            String resultDir = appConfig.getStorage().getResultDir();
            Path taskResultPath = Paths.get(resultDir, task.getId().toString());
            Files.createDirectories(taskResultPath);
            
            int matchedCount = 0;
            String datasetRoot = appConfig.getStorage().getDatasetRoot();
            
            for (MultipartFile rgbFile : rgbImages) {
                String rgbFilenameRaw = rgbFile.getOriginalFilename();
                // Extract base name in case the client sent relative paths (e.g., "rgb/1.jpg" or "low/1.jpg")
                String rgbFilename = Paths.get(rgbFilenameRaw).getFileName().toString();
                // Look for result_<rgb_filename> in result folder
                String resultFilename = "result_" + rgbFilename;
                Path resultImagePath = resultFolder.resolve(resultFilename);
                
                if (Files.exists(resultImagePath)) {
                    // Copy to task result directory
                    Path storedResult = taskResultPath.resolve(resultFilename);
                    Files.copy(resultImagePath, storedResult, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                    // Read image dimensions for YOLO coordinate conversion
                    BufferedImage img = ImageIO.read(rgbFile.getInputStream());
                    int imgW = img != null ? img.getWidth() : 640;
                    int imgH = img != null ? img.getHeight() : 480;

                    // Load detections from labels
                    List<DetectionResponse.Detection> detections = loadDetectionsFromLabels(
                        rgbFilename, modelName, imgW, imgH);
                    
                    // Calculate class counts from detections
                    Map<String, Integer> displayCounts = countsFromDetections(detections);
                    
                    // For LLE-MT model: find and include the corresponding RGB (normal light) image URL
                    String rgbImageUrl = null;
                    if (isLLEMT) {
                        rgbImageUrl = findRgbImageUrl(rgbFilename, datasetRoot);
                    }
                    
                    resultImages.add(new com.multispectral.dto.BatchDetectionResponse.ResultImage(
                        rgbFilename,
                        "/data/results/" + task.getId() + "/" + resultFilename,
                        displayCounts,
                        detections,
                        rgbImageUrl
                    ));
                    matchedCount++;
                }
            }
            
            if (matchedCount == 0) {
                String msg = "No matching result images found. " +
                           "Expected format in result folder: result_<rgb_filename>. " +
                           "Found " + rgbImages.size() + " RGB images but 0 matching results.";
                task.setStatus(DetectionTask.TaskStatus.FAILED);
                task.setErrorMessage(msg);
                task.setCompletedAt(LocalDateTime.now());
                taskRepository.save(task);
                
                com.multispectral.dto.BatchDetectionResponse errorResponse = 
                    new com.multispectral.dto.BatchDetectionResponse();
                errorResponse.setTaskId(task.getId());
                errorResponse.setStatus("FAILED");
                errorResponse.setModelName(modelName);
                errorResponse.setErrorMessage(msg);
                return errorResponse;
            }
            
            // Simulate performance metrics based on image count (model-dependent per-image time)
            int imageCount = matchedCount;
            long perImageMs = simulatePerImageTimeMs(modelName);
            long totalMs = perImageMs * imageCount;
            double fps = Math.round((1000.0 / perImageMs) * 100.0) / 100.0;
            
            com.multispectral.dto.BatchDetectionResponse.PerformanceMetrics metrics = 
                new com.multispectral.dto.BatchDetectionResponse.PerformanceMetrics();
            metrics.setInferenceTimeMs(totalMs);
            metrics.setFps(fps);
            
            // Save batch detection results as JSON
            Map<String, Object> batchResultsData = new LinkedHashMap<>();
            List<Map<String, Object>> batchResults = new ArrayList<>();
            for (com.multispectral.dto.BatchDetectionResponse.ResultImage resultImg : resultImages) {
                Map<String, Object> imgResult = new LinkedHashMap<>();
                imgResult.put("filename", resultImg.getFilename());
                imgResult.put("url", resultImg.getUrl());
                imgResult.put("detections", resultImg.getDetections());
                imgResult.put("classCounts", resultImg.getClassCounts());
                imgResult.put("rgbImageUrl", resultImg.getRgbImageUrl());
                batchResults.add(imgResult);
            }
            batchResultsData.put("resultImages", batchResults);
            String batchResultsJson = objectMapper.writeValueAsString(batchResultsData);
            task.setDetectionResults(batchResultsJson);
            task.setDetectionMode("batch");
            // Store the dataset root path for reference
            task.setInputFolderPath(datasetRoot != null ? datasetRoot : resultFolder.toString());
            
            // Update task
            task.setStatus(DetectionTask.TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            task.setInferenceTimeMs(totalMs);
            task.setFps(fps);
            task.setDetectionCount(matchedCount);
            taskRepository.save(task);
            
            logService.logInfo(SystemLog.LogType.TASK_COMPLETED,
                              "Batch detection completed (model=" + modelName + 
                              ", images=" + matchedCount + "): " + task.getId(),
                              user.getId(), task.getId());
            
            com.multispectral.dto.BatchDetectionResponse response = 
                new com.multispectral.dto.BatchDetectionResponse();
            response.setTaskId(task.getId());
            response.setStatus("COMPLETED");
            response.setModelName(modelName);
            response.setMetrics(metrics);
            response.setResultImages(resultImages);
            
            return response;
            
        } catch (Exception e) {
            logService.logError(SystemLog.LogType.INFERENCE_ERROR,
                               "Batch detection failed: " + e.getMessage(),
                               user.getId(), null, e);
            
            com.multispectral.dto.BatchDetectionResponse errorResponse = 
                new com.multispectral.dto.BatchDetectionResponse();
            errorResponse.setStatus("FAILED");
            errorResponse.setModelName(modelName);
            errorResponse.setErrorMessage(e.getMessage());
            return errorResponse;
        }
    }
}