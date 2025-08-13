package com.hospital.wx.Service;

import com.hospital.wx.pojo.PatientUserInfo;
import com.tencentcloudapi.mrs.v20200910.models.PatientInfo;

import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-上午11:17
 */
public interface PatientInfoService {

void InsertPatientInfo(PatientUserInfo patientUserInfo);

HashMap  selectPatientUserInfoByuserId(Integer userId);

    void updatePatientUserInfo(PatientUserInfo patientUserIfo);

    //更具用户id查找患者是否存在
    Boolean SelectPatientUserInfoById();
}
