package com.edu.common.rbac;

import com.edu.entity.TbUsers;
import java.util.Set;

public interface RbacService {

    boolean hasRequestPermission(TbUsers user, String method, String uri);

    boolean hasFullAccess(TbUsers user);

    Set<String> getUserPermissions(TbUsers user);

    void evictUserPermissions(Integer userId);
}
