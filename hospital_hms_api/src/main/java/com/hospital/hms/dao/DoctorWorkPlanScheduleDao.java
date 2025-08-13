package com.hospital.hms.dao;

import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午9:48
 */
@Mapper
public interface DoctorWorkPlanScheduleDao {

    //新增门诊日程表
    void insert(DoctorWorkPlanSchedule enity);

    //查询门诊日程表   Redis中  //修改医生出诊信息会显信息
    ArrayList<HashMap> selectScheduleByWorkPlanId(int workPlanId);

    //查询医生出诊表
    ArrayList<HashMap> selectScheduleByDateAndByDeptSubId(Map map);

  //查询选中时段的总挂号人数
    long selectScheduleByNum(ArrayList<Integer> ids);

    //删除选中的时段
    void DeleteScheduleSolt(ArrayList<Integer> ids);

    //删除门诊时间段
    void deleteDoctorWorkPlanScheduleByworkPlanId(Integer id);

}
