package com.hospital.hms.service;

import com.hospital.common.utils.PageUtils;
import com.hospital.hms.pojo.MedicalDeptSub;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-上午12:21
 */
public interface MedicalDeptSubService {
    /*科室诊室分页查询*/
   PageUtils SelectMeDeSuCondBypage(Map map);

   /*添加诊室信息*/
    void InsetMeicalDeptSub(Map map);

    /*更具id查询诊室*/
    HashMap SelectMedicalDeptById(Integer id);

        /*删除诊室信息化*/
    void DelecteMedicalDept(Integer[] ids);
    /*修改诊室*/
    void UpdateMedicalDept(Map map);
}
