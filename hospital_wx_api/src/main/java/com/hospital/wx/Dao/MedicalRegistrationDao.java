package com.hospital.wx.Dao;

import com.hospital.wx.pojo.PatientRegistration;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午2:43
 */
@Mapper
public interface MedicalRegistrationDao {
    //查询患者当天挂号次数
    Integer SelectMedicalRegistrationByIdAndDate(Map map);

    //判断该天是否挂了当天的号
    Integer hasRisterdTody(Map parm);

    //保存挂号记录
    int Insert(PatientRegistration patientRegistration);

    //更新付款状态
    int updatePaymentStatus(Map param);

    long selectRegistrationCount(Map param);
    HashMap selectRegistrationInfo(Map param);
    ArrayList<HashMap> selectRegistrationByPage(Map param);
}
