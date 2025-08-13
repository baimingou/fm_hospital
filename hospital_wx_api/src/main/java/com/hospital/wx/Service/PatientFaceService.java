package com.hospital.wx.Service;

import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午6:08
 */
public interface PatientFaceService {

    //进行每日的人脸验证
    public boolean verifyFaceModel(int userId,String photo);

    void createFaceModel(Map param);
}
