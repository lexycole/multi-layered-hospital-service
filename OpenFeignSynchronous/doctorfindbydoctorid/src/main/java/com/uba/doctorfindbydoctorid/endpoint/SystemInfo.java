package com.uba.doctorfindbydoctorid.endpoint;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

@Component
public class SystemInfo {

    private static final Logger logger = LoggerFactory.getLogger(SystemInfo.class);
    private Map<String, String> systemDetails;
    public SystemInfo() {
        logger.info("Initializing SystemInfo component");
        systemDetails = new LinkedHashMap<>();
        // Operating system name
        String osName = System.getProperty("os.name");
        String osVersion = System.getProperty("os.version");
        String osArchitecture = System.getProperty("os.arch");

        logger.info("Detected OS Name: {}", osName);
        logger.info("Detected OS Version: {}", osVersion);
        logger.info("Detected OS Architecture: {}", osArchitecture);

        systemDetails.put("os.name", osName);
        systemDetails.put("os.version", osVersion);
        systemDetails.put("os.arch", osArchitecture);

        logger.info("SystemInfo initialized successfully with {} entries", systemDetails.size());
    }

    @JsonAnyGetter
    public Map<String, String> getsystemDetails() {
        logger.debug("Fetching system details. Current size: {}", systemDetails.size());
        return this.systemDetails;
    }

    public void setSystemDetails(Map<String, String> systemDetails) {
        logger.info("Updating system details. New size: {}", systemDetails.size());
        this.systemDetails = systemDetails;
    }
}