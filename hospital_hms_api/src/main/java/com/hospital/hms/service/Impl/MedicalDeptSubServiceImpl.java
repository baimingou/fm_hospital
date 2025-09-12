package com.hospital.hms.service.Impl;

import cn.hutool.core.map.MapUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.MedicalDeptSubDao;
import com.hospital.hms.pojo.MedicalDeptSub;
import com.hospital.hms.service.MedicalDeptSubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-上午10:30
 */
@Service
public class MedicalDeptSubServiceImpl  implements MedicalDeptSubService {
    @Autowired
    MedicalDeptSubDao medicalDeptSubDao;

    @Override
    public PageUtils SelectMeDeSuCondBypage(Map map) {
        Long l = medicalDeptSubDao.SelectCont(map);
        /*如果不满足条件l==0*/
        if (l==0){
             return new PageUtils(Collections.emptyList(),
                     l, MapUtil.getInt(map,"page"),
                     MapUtil.getInt(map,"length"));
        }
        /*有满足的条件的时候*/
        List<Map<String, Object>> maps = medicalDeptSubDao.SelectMeDeSuCondBypage(map);
        return new PageUtils(maps,l,MapUtil.getInt(map,"page"),
                MapUtil.getInt(map,"length"));
    }

    @Override
    @Transactional
    public void InsetMeicalDeptSub(Map map) {
        medicalDeptSubDao.InsertMedicalDeptSub(map);
    }

    @Override
    public HashMap SelectMedicalDeptById(Integer id) {
      return   medicalDeptSubDao.SelectMediaclDeptSubById(id);
    }


    @Override
    @Transactional
    public int  DelecteMedicalDept(Integer[] ids) {
        int i = medicalDeptSubDao.selectDoctorCountBySubIds(ids);
        if (i>0){
            return 0;
        }
        return medicalDeptSubDao.DeleteMedicalDeptSubByIds(ids);
    }

    @Override
    @Transactional
    public void UpdateMedicalDept(Map map) {
        medicalDeptSubDao.UpdateMedicalDeptSub(map);
    }

}
