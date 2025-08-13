package com.hospital.hms.dao;

import com.hospital.hms.pojo.DoctorWorkPlan;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午5:19
 */
@Mapper
public interface DoctorWorkPlanDao {
//    判断医生是否有出诊计划
        Integer selectDoctorworkplanByToday(Map map);

        //增加医生出诊计划
      void InsertDoctorDoctorWorkplain(DoctorWorkPlan plan);


      //查看医生出诊计划表
      ArrayList<HashMap> selectDoctorWoekPlanByTime(Map map);

    //更新门诊人数上限
    void UpateMaxmimum(Map map);

    //查询实际门诊的人数
    long selectByDoctorWorkPlanNum(Integer id);

    //删除门诊信息
    void DeleteDoctorWorkPlanById(Integer id);
}

