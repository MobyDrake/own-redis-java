package com.mobydrake;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class Storage {

    private final Map<String, String> storage = new HashMap<>();
    private final Map<String, LocalDateTime> dataByExpire = new HashMap<>();

    public void set(String key, String value) {
        storage.put(key, value);
    }

    public void set(String key, String value, int timeExpire, TimeUnit timeUnit) {
        LocalDateTime expiryTime = LocalDateTime.now().plus(timeExpire, timeUnit.toChronoUnit());
        storage.put(key, value);
        dataByExpire.put(key, expiryTime);
    }

    public String get(String key) {
        String data = null;
        if (dataByExpire.containsKey(key)) {
            LocalDateTime expiryTime = dataByExpire.get(key);
            if (expiryTime.isAfter(LocalDateTime.now())) {
                data = storage.get(key);
            } else {
                storage.remove(key);
                dataByExpire.remove(key);
            }
        } else {
            data = storage.get(key);
        }
        return data;
    }
}
