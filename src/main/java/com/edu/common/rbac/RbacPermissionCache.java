package com.edu.common.rbac;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class RbacPermissionCache {

    private final ConcurrentHashMap<Integer, Set<String>> userPermissions = new ConcurrentHashMap<>();

    public Set<String> get(Integer userId) {
        return userPermissions.get(userId);
    }

    public void put(Integer userId, Set<String> permissions) {
        if (userId == null) {
            return;
        }
        userPermissions.put(userId, permissions == null ? Collections.emptySet() : Set.copyOf(permissions));
    }

    public void evict(Integer userId) {
        if (userId != null) {
            userPermissions.remove(userId);
        }
    }

    public void evictAll() {
        userPermissions.clear();
    }
}
