package com.uba.doctorfindbydoctorid.endpoint;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.DeleteOperation;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.stereotype.Component;

@Component
@Endpoint(id = "system-endpoint")
public class MyCustomEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(MyCustomEndpoint.class);

    @Autowired
    SystemInfo systemInfo;

    @ReadOperation
    public SystemInfo system() {
        logger.info("Fetching full system information");
        return systemInfo;
    }

    @ReadOperation
    public String readSystemInfoByName(@Selector String name) {
        logger.info("Fetching system info by key: {}", name);

        String info = systemInfo.getsystemDetails().get(name);

        if (info == null) {
            logger.warn("No system info found for key: {}", name);
        } else {
            logger.info("System info found for key: {} -> {}", name, info);
        }

        return info;
    }

    @WriteOperation
    public SystemInfo updateSystemInfo_statusOK(String name) {

        logger.info("Write operation triggered for key: {}", name);

        if ("processors".equals(name)) {
            logger.info("Updating processors count dynamically");

            Map<String, String> details = systemInfo.getsystemDetails();
            String processorCount = Runtime.getRuntime().availableProcessors() + "";

            details.put(name, processorCount);
            systemInfo.setSystemDetails(details);

            logger.info("Processors updated to: {}", processorCount);
        } else {
            logger.warn("Write operation called with unsupported key: {}", name);
        }
        return systemInfo;
    }

//	@WriteOperation
//	public SystemInfo updateSystemInfo_statusNoContent(String name) {
//		// perform write operation
//		System.out.println(name);
//		if (name.equals("processors")) {
//			System.out.println("adding extra info");
//			Map<String, String> details = systemInfo.getsystemDetails();
//			details.put(name, Runtime.getRuntime().availableProcessors() + "");
//			systemInfo.setSystemDetails(details);
//		}
//		return systemInfo;
//
//	}

//	@DeleteOperation
//	public void modifySystemInfo__pathVariable(@Selector String name) {
//		// delete operation
//		systemInfo.getsystemDetails().remove(name);
//	}

	@DeleteOperation
	public void modifySystemInfo_queryParam(String name) {
		// delete operation
		systemInfo.getsystemDetails().remove(name);
	}

}

