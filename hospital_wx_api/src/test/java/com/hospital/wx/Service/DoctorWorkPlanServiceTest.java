package com.hospital.wx.Service;

import com.hospital.wx.Dao.DoctorWorkPlan;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午10:56
 */
@SpringBootTest
class DoctorWorkPlanServiceTest {

    @Autowired
    DoctorWorkPlan doctorWorkPlan;

    @Autowired
    RedisTemplate redisTemplate;
//
//    @Test
//    void selectDoctorWorkPlanByDataAndDeptSubId() {
//        HashMap<String, String> map = new HashMap<>();
//        map.put("deptSubId", "1");
//        map.put("startDate", "2025-05-23");
//        map.put("endDate", "2025-05-30");
//        ArrayList<HashMap> list = doctorWorkPlan.SelectDoctorWorkPlanByDeptIdAndByData(map);
//        assertNotNull(list, "查询结果不应为空");
//    }
    @Test
    public void GetRedisAll(){

    }
}