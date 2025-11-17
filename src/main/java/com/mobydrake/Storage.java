package com.mobydrake;

import java.time.LocalDateTime;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Storage {

    private final Map<String, String> storage = new HashMap<>();
    private final Map<String, LocalDateTime> dataByExpire = new HashMap<>();
    private final Map<String, LinkedList<String>> listByKey = new HashMap<>();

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

    /**
     * Added elements at the end list
     * @param listName name of list
     * @param elements elements ad
     * @return current count of elements
     */
    public int putList(String listName, List<String> elements) {
        Deque<String> deque = listByKey.computeIfAbsent(listName, _ -> new LinkedList<>());
        deque.addAll(elements);
        return deque.size();
    }

    /**
     * Added elements at the start list
     * @param listName name of list
     * @param elements elements ad
     * @return current count of elements
     */
    public int pushList(String listName, List<String> elements) {
        Deque<String> deque = listByKey.computeIfAbsent(listName, _ -> new LinkedList<>());
        elements.forEach(deque::push);
        return deque.size();
    }

    /**
     * Get list by name
     * @param listName name of list
     * @return Unmodifiable list
     */
    public List<String> getList(String listName) {
        LinkedList<String> list = listByKey.get(listName);
        return list != null ? list : List.of();
    }

    public List<String> getList(String listName, int startIndex, int stopIndex) {
        if (!listByKey.containsKey(listName)) {
            return List.of();
        }
        List<String> list = listByKey.get(listName);
        int start = getIndex(startIndex, list.size());
        int end = Math.min(getIndex(stopIndex, list.size()), list.size());
        if (list.size() < start) {
            return List.of();
        }
        return IntStream.rangeClosed(start, end)
                .mapToObj(list::get)
                .collect(Collectors.toList());
    }

    public String pop(String listName) {
        Deque<String> list = listByKey.get(listName);
        return list == null || list.isEmpty()
                ? null
                : list.pop();
    }

    private int getIndex(int index, int listSize) {
        int resultIndex;
        if (Math.abs(index) > listSize) {
            resultIndex = 0;
        } else if (index < 0) {
            resultIndex = listSize - Math.abs(index);
        } else {
            resultIndex = index;
        }

        return resultIndex;
    }
}
