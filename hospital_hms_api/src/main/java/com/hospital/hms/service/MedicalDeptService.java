package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;
import com.hospital.hms.controller.form.InsertMedicalDeptForm;
import com.hospital.hms.pojo.MedicalDept;

import java.util.*;

/**
 * Oauthor zms
 * Ocreate 2025- 0512-下午7:25
 */

public interface MedicalDeptService {
    /*显示为分页*/
        PageUtils selectConditionByPage(Map<String,Object> parm);
    /*添加医疗科室*/
    void InsertMedicalDept(InsertMedicalDeptForm imd);

    /*删除科室*/
    void deleteMedicalDept(Integer[] ids);

   HashMap selectMedicalDeptById(Integer id);

    void updateMedicalDeptById(MedicalDept medicalDept);

    List<HashMap> selectDeptAll();

      HashMap selectDeptandSub();
}
