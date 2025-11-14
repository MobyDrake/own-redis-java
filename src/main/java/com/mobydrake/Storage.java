package com.mobydrake;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Storage {

    private final Map<String, String> storage = new HashMap<>();
    private final Map<String, LocalDateTime> dataByExpire = new HashMap<>();
    private final Map<String, List<String>> listByKey = new HashMap<>();

    public void set(String key, String value) {
        storage.put(key, value);
    }

    public void set(String key, String value, TimeUnit timeUnit, int timeExpire) {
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

    public int putList(String key, List<String> elements) {
        List<String> list = listByKey.computeIfAbsent(key, _ -> new ArrayList<>());
        list.addAll(elements);
        return list.size();
    }

    public List<String> getList(String key) {
        return listByKey.get(key);
    }

    public List<String> getList(String listName, int startIndex, int stopIndex) {
        if (!listByKey.containsKey(listName)) {
            return List.of();
        }
        List<String> list = listByKey.get(listName);
        if (list.size() < startIndex) {
            return List.of();
        }
        int endIndex = Math.min(stopIndex, list.size());
        return IntStream.rangeClosed(startIndex, endIndex)
                .mapToObj(list::get)
                .collect(Collectors.toList());
    }
}
