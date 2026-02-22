package com.multispectral.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    
    private Inference inference = new Inference();
    private Storage storage = new Storage();
    private Security security = new Security();
    private DeepSeek deepSeek = new DeepSeek();

    public DeepSeek getDeepSeek() {
        return deepSeek;
    }

    public void setDeepSeek(DeepSeek deepSeek) {
        this.deepSeek = deepSeek;
    }

    public Inference getInference() {
        return inference;
    }
    
    public void setInference(Inference inference) {
        this.inference = inference;
    }
    
    public Storage getStorage() {
        return storage;
    }
    
    public void setStorage(Storage storage) {
        this.storage = storage;
    }
    
    public Security getSecurity() {
        return security;
    }
    
    public void setSecurity(Security security) {
        this.security = security;
    }
    
    public static class Inference {
        private Service service = new Service();
        
        public Service getService() {
            return service;
        }
        
        public void setService(Service service) {
            this.service = service;
        }
        
        public static class Service {
            private String url = "http://localhost:8000";
            private int timeout = 30000;
            
            public String getUrl() {
                return url;
            }
            
            public void setUrl(String url) {
                this.url = url;
            }
            
            public int getTimeout() {
                return timeout;
            }
            
            public void setTimeout(int timeout) {
                this.timeout = timeout;
            }
        }
    }
    
    public static class Storage {
        private String uploadDir = "./data/uploads";
        private String resultDir = "./data/results";
        private String datasetRoot = "./data/dataset"; // Root directory for batch processing
        
        public String getUploadDir() {
            return uploadDir;
        }
        
        public void setUploadDir(String uploadDir) {
            this.uploadDir = uploadDir;
        }
        
        public String getResultDir() {
            return resultDir;
        }
        
        public void setResultDir(String resultDir) {
            this.resultDir = resultDir;
        }
        
        public String getDatasetRoot() {
            return datasetRoot;
        }
        
        public void setDatasetRoot(String datasetRoot) {
            this.datasetRoot = datasetRoot;
        }
    }
    
    public static class Security {
        private int sessionTimeout = 3600;

        public int getSessionTimeout() {
            return sessionTimeout;
        }

        public void setSessionTimeout(int sessionTimeout) {
            this.sessionTimeout = sessionTimeout;
        }
    }

    public static class DeepSeek {
        private String apiKey = "";
        private String apiUrl = "https://api.deepseek.com";
        private String model = "deepseek-chat";
        private int timeout = 60000;

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }
    }
}
