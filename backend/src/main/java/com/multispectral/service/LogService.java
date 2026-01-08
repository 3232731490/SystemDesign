package com.multispectral.service;

import com.multispectral.entity.SystemLog;
import com.multispectral.repository.SystemLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;

@Service
@Transactional
public class LogService {
    
    @Autowired
    private SystemLogRepository logRepository;
    
    public void logInfo(SystemLog.LogType type, String message, Long userId, Long taskId) {
        SystemLog log = new SystemLog();
        log.setLevel(SystemLog.LogLevel.INFO);
        log.setType(type);
        log.setUserId(userId);
        log.setTaskId(taskId);
        log.setMessage(message);
        logRepository.save(log);
    }
    
    public void logWarn(SystemLog.LogType type, String message, Long userId, Long taskId) {
        SystemLog log = new SystemLog();
        log.setLevel(SystemLog.LogLevel.WARN);
        log.setType(type);
        log.setUserId(userId);
        log.setTaskId(taskId);
        log.setMessage(message);
        logRepository.save(log);
    }
    
    public void logError(SystemLog.LogType type, String message, Long userId, Long taskId, Exception e) {
        SystemLog log = new SystemLog();
        log.setLevel(SystemLog.LogLevel.ERROR);
        log.setType(type);
        log.setUserId(userId);
        log.setTaskId(taskId);
        log.setMessage(message);
        
        if (e != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            String stack = sw.toString();
            // Truncate to avoid DB column overflow (5000 chars)
            int maxLen = 4800;
            if (stack.length() > maxLen) {
                stack = stack.substring(0, maxLen) + "...(truncated)";
            }
            log.setErrorStack(stack);
        }
        
        logRepository.save(log);
    }
}
