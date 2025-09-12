package com.hospital.wx.Dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午9:17
 */
@Mapper
public interface DoctorWorkPlan {

    //查询医生排班
    ArrayList<HashMap> SelectDoctorWorkPlanByDeptIdAndByData(HashMap map);

    ArrayList<HashMap> getDoctorShiftDetailsBySubIdAndDate(Map param);

    //查询医生挂号时显示时段信息接口
    ArrayList<HashMap> SelectDoctorFromSlot(Map map);
    //更新挂号总人数
    int UpdateDoctorNumById(Map map);

    //更新时段挂号人数
    int UpdateWorkScheduleByid(Map map);

    //<!--  挂号失败释放挂号锁定人数  -->
    int releaseRegistrationLock1(String outTradeNo);

    int releaseRegistrationLock2(String outTradeNo);

}

