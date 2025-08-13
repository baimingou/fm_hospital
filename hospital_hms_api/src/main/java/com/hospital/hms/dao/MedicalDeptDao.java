package com.hospital.hms.dao;

import com.hospital.hms.controller.form.DeleteMedicalDeptByIdsForm;
import com.hospital.hms.controller.form.InsertMedicalDeptForm;
import com.hospital.hms.pojo.MedicalDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Mapper
public interface MedicalDeptDao {

/*分页查询接口*/
     List<HashMap<String,Object>> selectConditionByPage(Map<String,Object> parm);
/*查询满足条件的数量*/
     long selectConditionByPageCount(Map param);

     /*插入科室*/
     void InsertMedicalDept(InsertMedicalDeptForm imd);


     /*删除科室*/
     void deleteMedicalDept(Integer[] ids);
     /*判断该科室有没有关联的诊室*/
     long selectMedicalDeptByIds(Integer[] ids);

       HashMap selectMedicalDeptById(Integer id);

     void updateMedicalDeptById(MedicalDept medicalDept);

    List<HashMap> selectDeptAll();

    ArrayList<HashMap> selectDeptAndSub();



}
