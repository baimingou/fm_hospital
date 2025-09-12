package com.hospital.hms.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.common.exception.GlobalException;
import com.hospital.hms.dao.DoctorWorkPlanDao;
import com.hospital.hms.pojo.DoctorWorkPlan;
import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import com.hospital.hms.service.DoctorWorkplanService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午5:29
 */
@Service
@Log4j2
public class DoctorWorKplanServiceImpl implements DoctorWorkplanService {
    @Autowired
    DoctorWorkPlanDao doctorWorkPlanDao;

    @Autowired
    DoctorWorkPlanScheduleService doctorWorkPlanScheduleService;
    @Override
    public String insert(Map map) {
        try {
//        判断医生当天是否有出诊计划
            Integer id = doctorWorkPlanDao.selectDoctorworkplanByToday(map);
            if (id != null) {
                log.info("医生已经有今天的出诊计划，医生ID: {}", map.get("doctorId"));
                return "该医生已经有出诊计划了";
            }
            DoctorWorkPlan doctorWorkPlan = BeanUtil.toBean(map, DoctorWorkPlan.class);
            doctorWorkPlan.setMaximum(Integer.parseInt(map.get("totalMaximum").toString()));
            // 保存出诊计划
            doctorWorkPlanDao.InsertDoctorDoctorWorkplain(doctorWorkPlan);
            log.info("医生的出诊计划插入成功，出诊计划ID: {}", doctorWorkPlan.getId());
            // 获取医生出诊的时间段
            Integer[] slots = (Integer[]) map.get("slots");
            int slotMaximum = Integer.parseInt(map.get("slotMaximum").toString());
            ArrayList<DoctorWorkPlanSchedule> scheduleList = new ArrayList<>();
            //根据时间段循环添加DoctorWorkPlanSchedule记录
            for (Integer slot : slots) {
                /**
                 * 循环时间段生成医生出诊表记录
                 * */
                DoctorWorkPlanSchedule doctorWorkPlanSchedule = BeanUtil.toBean(map, DoctorWorkPlanSchedule.class);
                //设置门诊日程表的ID
                doctorWorkPlanSchedule.setWorkPlanId(doctorWorkPlan.getId());
                //设置具体的时段
                doctorWorkPlanSchedule.setSlot(slot);
                //设置时段人数
                doctorWorkPlanSchedule.setMaximum(slotMaximum);
                scheduleList.add(doctorWorkPlanSchedule);
            }
            // 保存出诊计划日程
            doctorWorkPlanScheduleService.insert(scheduleList);
        } catch (Exception e) {
            log.error("插入医生出诊计划或出诊时间段时发生错误", e);
            throw new GlobalException("插入医生出诊计划或出诊时间段失败", e);
        }
        return "";
    }

    @Override
    public JSONArray  selectWorkPlanBytime(Map param, List dateList) {
        ArrayList<HashMap> list = doctorWorkPlanDao.selectDoctorWoekPlanByTime(param);
//                        deptName, deptSubId, deptSubName, doctorName, workPlanId, date
//                <==        Row: 口腔科, 1, 口腔颌面外科, 韩倩倩, 135, 2025-08-24
//                <==        Row: 口腔科, 1, 口腔颌面外科, 赵六测试, 136, 2025-08-24

        // 创建一个Map，以deptSubId为key，存储每个科室的出诊计划
        Map<Integer, HashMap> tempResult = new HashMap<>();
        for (HashMap one : list) {
            // 从查询结果中获取相关字段
            String deptName = MapUtil.getStr(one, "deptName");
            int deptSubId = MapUtil.getInt(one, "deptSubId");
            String deptSubName = MapUtil.getStr(one, "deptSubName");
            String doctorName = MapUtil.getStr(one, "doctorName");
            String date = MapUtil.getStr(one, "date");

            /**
             * 如果当前deptSubId的记录不存在，则初始化
             * 使用LinkedHashMap是为了保证数据的有序（按照顺序存储）
             * */
            if (!tempResult.containsKey(deptSubId)) {
                HashMap temp = new HashMap() {{
                    put("deptName", deptName); // 存储科室名称
                    put("deptSubId", deptSubId); // 存储诊室ID
                    put("deptSubName", deptSubName); // 存储诊室名称
                    put("plan", new LinkedHashMap<>() {{ // 存储日期对应的医生排班
                        put(date, new ArrayList<>() {{ // 初始化当前日期的医生列表
                            add(doctorName);
                        }});
                    }});
                }};
                tempResult.put(deptSubId, temp); // 将当前科室的计划存入tempResult
            } else {                                                                  //deptSubId:{deptName:name...,plan: {date [doctorname1,doctorname2]}
                // 若已存在该deptSubId，则获取对应的计划
                HashMap map = tempResult.get(deptSubId);

                //结构如下： "2025-02-13": ["韩倩倩", "赵六", "李雨萌"]
                LinkedHashMap plan = (LinkedHashMap) map.get("plan");

                // 若当前日期不存在，则初始化一个医生列表
                if (!plan.containsKey(date)) {
                    plan.put(date, new ArrayList<>());
                }
                // 获取当前日期的医生列表，并添加新的医生
                ArrayList doctors = (ArrayList) plan.get(date);
                doctors.add(doctorName);
            }
        }


        //检查时间列表中缺少的时间段，并添加
        for (Object obj : tempResult.values()) {
            HashMap map = (HashMap) obj;
            LinkedHashMap plan = (LinkedHashMap) map.get("plan");

            for (Object dateObj : dateList) {
                String date = (String) dateObj;
                if (!plan.containsKey(date)) {
                    plan.put(date, new ArrayList<>());
                }
            }
        }

        //将plan进行时间上的排序
        tempResult.values().forEach(map -> {
            TreeMap<String, ArrayList> sortedPlan = new TreeMap<>((d1, d2) -> new DateTime(d1).isAfter(new DateTime(d2)) ? 1 : -1);

            LinkedHashMap plan = (LinkedHashMap) map.get("plan");

            sortedPlan.putAll(plan);

                //sortPlan    date :[doctorname1,doctorname2]，date2:[ doctorname1,doctorname2

            // 替换原有的计划结构，转换为List<Map>格式
            map.replace("plan", new ArrayList<>());


            sortedPlan.forEach((key, vauls) -> {
                ((ArrayList) map.get("plan")).add(new HashMap<String, Object>() {{
                    put("date", key); // 存储日期
                    put("doctors",vauls); // 存储该日期的医生列表
                }});
            });
        });
//        sortedPlan.forEach((key, values) -> {
//            Map<String, Object> dateEntry = new HashMap<>();
//            dateEntry.put("date", key); // 存储日期
//            dateEntry.put("doctors", values); // 存储该日期的医生列表
//            ((ArrayList) map.get("plan")).add(dateEntry);
//        });


        // 将最终结果转换为JSONArray并返回，只需要返回值就可以了
        return JSONUtil.parseArray(tempResult.values());
 }
}