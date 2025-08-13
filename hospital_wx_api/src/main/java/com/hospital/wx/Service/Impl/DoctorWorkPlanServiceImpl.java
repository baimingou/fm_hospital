package com.hospital.wx.Service.Impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateRange;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.wx.Dao.DoctorWorkPlan;
import com.hospital.wx.Service.DoctorWorkPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午9:41
 */
@Service
public class DoctorWorkPlanServiceImpl implements DoctorWorkPlanService {

    @Autowired
    DoctorWorkPlan doctorWorkPlan;
    @Override
    public ArrayList<HashMap> SelectDoctorWorkPlanByDataAndDeptSubId(HashMap map) {
        ArrayList<HashMap> list = doctorWorkPlan.SelectDoctorWorkPlanByDeptIdAndByData(map);
        DateTime startDate = DateUtil.parse(MapUtil.getStr(map, "startDate"));
        DateTime endtDate = DateUtil.parse(MapUtil.getStr(map, "endDate"));
//生成时间范围
        DateRange range = DateUtil.range(startDate, endtDate, DateField.DAY_OF_MONTH);
        ArrayList<HashMap> resultList = new ArrayList<>();

// 先处理已有出诊数据，标记状态
        for (HashMap<String, Object> parm : list) {
            parm.put("status", "出诊");
        }
// 遍历日期范围，添加无号日期
        for (DateTime date : range) {
            String dateStr = date.toDateStr();
            boolean hasRecord = false;
            // 检查是否有该日期的出诊记录
            for (HashMap<String, Object> parm : list) {
                if (parm.get("date").toString().equals(dateStr)) {
                    hasRecord = true;
                    resultList.add(parm);
                    break;
                }
            }
            // 如果没有记录，添加无号状态
            if (!hasRecord) {
                HashMap<String, Object> newMap = new HashMap<>();
                newMap.put("date", dateStr);
                newMap.put("status", "无号");
                resultList.add(newMap);
            }
        }
// 按日期排序
        Collections.sort(resultList, Comparator.comparing(m -> m.get("date").toString()));

// 现在resultList包含了完整的日期范围和对应的状态

        return resultList;
    }
    @Override
    public ArrayList<HashMap> getDoctorShiftDetailsBySubIdAndDate(Map param) {
        return doctorWorkPlan.getDoctorShiftDetailsBySubIdAndDate(param);
    }

    @Override
    public ArrayList<HashMap> selectDoctorWorkFromSlot(Map map) {
      return   doctorWorkPlan.SelectDoctorFromSlot(map);
    }


}
