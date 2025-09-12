package com.hospital.wx.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0519-下午8:55
 */

public interface PatientUserService {
    Map<String,Object> loginOrRegister(String code,String nickname,String photot,String sex);

    HashMap selectUserInfoById(int userId);

}
