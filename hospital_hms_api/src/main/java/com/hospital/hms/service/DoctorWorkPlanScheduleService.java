package com.hospital.hms.service;

import com.hospital.hms.pojo.DoctorWorkPlanSchedule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午9:52
 */
public interface DoctorWorkPlanScheduleService {


    void insert(ArrayList<DoctorWorkPlanSchedule> list);

    //查询医生出诊计划表
    ArrayList<HashMap> selectScheduleByDateAndByDeptSubId(Map map);

   HashMap selectScheduleByWorkPlanId(int workPlanId);

    void update(Map<String, Object> map);

        void deleteWorkPlan(int workPlanId);
    void deleteByWorkPlanId(int workPlanId);

}
