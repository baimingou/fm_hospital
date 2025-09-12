package com.hospital.hms.dao;

import com.hospital.hms.pojo.MedicalDeptSub;
import com.hospital.hms.pojo.MedicalDeptSubDoctor;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0513-下午11:43
 */
@Mapper
public interface MedicalDeptSubDao {
    /*分页查询科室诊室*/
    List<Map<String,Object>> SelectMeDeSuCondBypage(Map map);
    /*查询满足条件的数量*/
    Long SelectCont(Map map);
/*增加诊室科室信息*/
    void InsertMedicalDeptSub(Map map);

/*查询诊室信息(修改时显示)*/
    HashMap SelectMediaclDeptSubById(Integer id);
    /*修改诊室信息*/
        void UpdateMedicalDeptSub(Map map);

    int  DeleteMedicalDeptSubByIds(Integer[] ids);

    int selectDoctorCountBySubIds(Integer[] ids);
    /*增加诊室，部门，医生关系表*/
    void InsertMedicalDeptSubDoctor(MedicalDeptSubDoctor medicalDeptSubDoctor);


}
