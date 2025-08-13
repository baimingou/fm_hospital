package com.hospital.hms.service.Impl;

import cn.hutool.core.map.MapUtil;
import com.hospital.common.exception.GlobalException;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.controller.form.InsertMedicalDeptForm;
import com.hospital.hms.dao.MedicalDeptDao;
import com.hospital.hms.pojo.MedicalDept;
import com.hospital.hms.service.MedicalDeptService;
import org.checkerframework.checker.units.qual.K;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Oauthor zms
 * Ocreate 2025- 0512-下午7:41
 */
@Service
public class MedicalDeptServiceImpl implements MedicalDeptService {

    @Autowired
    MedicalDeptDao medicalDeptDao;

    @Override
    public PageUtils selectConditionByPage(Map parmm) {
        long l = medicalDeptDao.selectConditionByPageCount(parmm);
        //查询数据为0，既没有满足的数据
        if (l==0) {
//            返回空白页面
            return  new PageUtils(Collections.emptyList(),l,MapUtil.getInt(parmm,"page"),MapUtil.getInt(parmm,"length"));
        }
            List list = medicalDeptDao.selectConditionByPage(parmm);
            return new PageUtils(list,l,
                    MapUtil.getInt(parmm,"page"),
                    MapUtil.getInt(parmm,"length")
                    );
    }

    @Transactional
    @Override
    public void InsertMedicalDept(InsertMedicalDeptForm imd) {
        medicalDeptDao.InsertMedicalDept(imd);
    }

    @Transactional
    @Override
    public void deleteMedicalDept(Integer[] ids) {
        long l = medicalDeptDao.selectMedicalDeptByIds(ids);
//        如果该科室下没有关联诊室
        if (l==0) {
            medicalDeptDao.deleteMedicalDept(ids);
        }
        /*有关联的诊室*/
        else {
            throw new GlobalException("科室存在关联诊室，无法删除记录");
        }
    }

    @Override
    public HashMap selectMedicalDeptById(Integer id) {
      return   medicalDeptDao.selectMedicalDeptById(id);
    }


    @Override
    @Transactional
    public void updateMedicalDeptById(MedicalDept medicalDept) {
         medicalDeptDao.updateMedicalDeptById(medicalDept);
    }

    @Override
    public List<HashMap> selectDeptAll() {
     return    medicalDeptDao.selectDeptAll();
    }

    @Override
    public HashMap selectDeptandSub() {
        ArrayList<HashMap> list = medicalDeptDao.selectDeptAndSub();
        //定义结果集
        LinkedHashMap<String,ArrayList<HashMap>> map = new LinkedHashMap();
        // 遍历部门和子部门信息列表
        for (HashMap<String, Object> instance : list) {
            String deptName = (String) instance.get("deptName"); // 获取科室名称
            Integer subId = (Integer) instance.get("subId"); // 获取子部门ID
            String subName = (String) instance.get("subName"); // 获取子诊室名称
            // 将子部门信息添加到对应的部门列表中
            map.computeIfAbsent(deptName, k -> new ArrayList<>())
                    .add(new HashMap<>() {{
                        put("subId", subId);
                        put("subName", subName);
                    }});
        }
        return map;
    }
}
