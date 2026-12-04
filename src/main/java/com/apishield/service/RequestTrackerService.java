
package com.apishield.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RequestTrackerService {

    private static final int LIMIT = 5;
    private static final long WINDOW_MILLIS = 60_000;

    private final ConcurrentHashMap<String, RequestWindow> requestCounts =
            new ConcurrentHashMap<>();

    public boolean isAllowed(String ip) {

        long currentTime = System.currentTimeMillis();

        RequestWindow window = requestCounts.compute(ip, (key, oldWindow) -> {

            // First request or previous window expired
            if (oldWindow == null ||
                    currentTime - oldWindow.startTime >= WINDOW_MILLIS) {

                return new RequestWindow(currentTime, 1);
            }

            // Window is still active
            return new RequestWindow(
                    oldWindow.startTime,
                    oldWindow.count + 1
            );
        });

        return window.count <= LIMIT;
    }

    private static class RequestWindow {

        private final long startTime;
        private final int count;

        public RequestWindow(long startTime, int count) {
            this.startTime = startTime;
            this.count = count;
        }
    }
}
