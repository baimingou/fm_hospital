package com.hospital.hms.service;

import cn.hutool.json.JSONArray;

import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午5:27
 */
public interface DoctorWorkplanService {

//    新增门诊日程
    String insert(Map map);

    //查询门诊日程信息
    JSONArray selectWorkPlanBytime(Map map, List list);

    //
}
