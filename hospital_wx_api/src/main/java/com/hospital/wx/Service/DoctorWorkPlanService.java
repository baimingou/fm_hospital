package com.hospital.wx.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午9:38
 */
public interface DoctorWorkPlanService {

    //查询医生排班信息
    ArrayList<HashMap> SelectDoctorWorkPlanByDataAndDeptSubId(HashMap map);



    ArrayList<HashMap> getDoctorShiftDetailsBySubIdAndDate(Map param);

    ArrayList<HashMap> selectDoctorWorkFromSlot(Map map);
}
