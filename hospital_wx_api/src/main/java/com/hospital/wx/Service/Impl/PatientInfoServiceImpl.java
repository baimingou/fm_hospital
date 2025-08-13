package com.hospital.wx.Service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.wx.Dao.PatientInfoDao;
import com.hospital.wx.Service.PatientInfoService;
import com.hospital.wx.Service.PatientUserService;
import com.hospital.wx.pojo.PatientUserInfo;
import com.tencentcloudapi.mrs.v20200910.models.PatientInfo;
import lombok.extern.log4j.Log4j2;
import org.aspectj.apache.bcel.generic.RET;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-上午11:18
 */
@Service
@Log4j2
public class PatientInfoServiceImpl implements PatientInfoService {

    @Autowired
    PatientInfoDao patientInfoDao;

    @Override
    public void InsertPatientInfo(PatientUserInfo patientUserInfo) {
        patientInfoDao.InsertPatientInfo(patientUserInfo);
    }

    @Override
    public HashMap selectPatientUserInfoByuserId(Integer userId) {
        HashMap map = patientInfoDao.selectPatientUserInfoByuserId(userId);
        if (map!=null) {
            //将MedicalHistory转换为json数组
            JSONArray json = JSONUtil.parseArray(MapUtil.getStr(map, "medicalHistory"));
            map.replace("medicalHistory",json);
        }
        return map;
    }

    @Override
    public void updatePatientUserInfo(PatientUserInfo patientUserIfo) {
      patientInfoDao.update( patientUserIfo);
    }

    @Override
    public Boolean SelectPatientUserInfoById() {
        int id = StpUtil.getLoginIdAsInt();
        Integer sum = patientInfoDao.selectPatientInfoById(id);
        if (sum==0||sum==null){
            log.error("没有患者信息");
            return false;
        }
        return true;
    }

}

