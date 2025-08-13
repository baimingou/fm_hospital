package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-下午4:38
 */
public interface DoctorDaoService {
    /*查询医生分页*/
   PageUtils SelectDoctor(Map map);
   /*查询医生的详细信息*/
    Map SelectDoctorInformation(Integer id);

    /*插入医生*/
    void  InsertDoctor(Map parm);

    /*会显医生信息*/
    Map SelectDoctorByid(Integer id);

    void updateDoctor(Map<String, Object> parm);

    void DeleteDoctoe(Integer[] ids);

    void updatePicture(MultipartFile file, Integer doctorId);

    ArrayList<HashMap> SelectDoctorBySubId(Integer id);

}
