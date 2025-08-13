package com.hospital.hms.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Oauthor zms
 * Ocreate 2025- 0508-下午10:50
 */
public interface UserService {
    public Integer userlogin(HashMap map);

    Set<String> selectUserPrivileges(Integer userId);

    int updateUserPassword(Map map);
}
