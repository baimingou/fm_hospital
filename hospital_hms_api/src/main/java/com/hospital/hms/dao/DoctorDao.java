package com.hospital.hms.dao;

import com.hospital.hms.pojo.Doctor;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-下午3:39
 */
@Mapper
public interface DoctorDao {

    /*查询医生分页*/
    ArrayList<Map> SelectDoctor(Map map);

    /*查询满足条件数量的*/
    Long SelectDoctorCount(Map map);

    /*获取医生详细信息*/
    Map SelectDoctorInformation(Integer id);

    /*新增医生*/
    void InserDoctor(Doctor doctor);
    /*查询医生回显*/
    Map SelectDoctorById(Integer id);

    void updateDoctor(Map<String, Object> parm);

    void updateMedicalDeptSubDoctor(Map<String, Object> parm);

    void  DeleteDouctor(Integer[] ids);

    void DelteMeicalDeptSubDoctor(Integer[] ids);

    void UpdateDoctorPicture(Map map);

    ArrayList<HashMap> SelectDoctorBySubId(Integer id);
}
