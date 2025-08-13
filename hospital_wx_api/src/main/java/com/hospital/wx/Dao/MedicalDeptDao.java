package com.hospital.wx.Dao;

import com.hospital.wx.pojo.MedicalDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午8:01
 */

@Mapper
public interface MedicalDeptDao {

ArrayList<HashMap> SelectMedicalByOoutpatient(Map map);

//查询诊室
 ArrayList<HashMap> SelectMedicDeptSub(Integer id);
}
