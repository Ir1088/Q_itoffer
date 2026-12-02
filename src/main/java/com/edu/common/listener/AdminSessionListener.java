package com.edu.common.listener;

import com.edu.dto.admin.OnlineUserDTO;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class AdminSessionListener implements HttpSessionListener {

    private static final ConcurrentHashMap<String, OnlineUserDTO> onlineSessions = new ConcurrentHashMap<>();

    public static void add(String sessionId, OnlineUserDTO user) {
        onlineSessions.put(sessionId, user);
    }

    public static void remove(String sessionId) {
        onlineSessions.remove(sessionId);
    }

    public static List<OnlineUserDTO> getAll() {
        return new ArrayList<>(onlineSessions.values());
    }

    public static int count() {
        return onlineSessions.size();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        onlineSessions.remove(se.getSession().getId());
    }
}
