package com.hospital.wx.Service;

import com.hospital.wx.pojo.MedicalDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午8:11
 */


public interface MedicalDeptService {

    //查询门诊
    ArrayList<HashMap> SelectMedicalDeptByOutpatient(Map map);
    //查询诊室
    ArrayList<HashMap> SelectMedicalDeptSubByid(Integer id);
}
