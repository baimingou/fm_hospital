package com.hospital.wx.Service.Impl;

import com.hospital.wx.Dao.MedicalDeptDao;
import com.hospital.wx.Service.MedicalDeptService;
//import com.hospital.wx.Service.MedicalPatientService;
import com.hospital.wx.pojo.MedicalDept;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Handler;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午8:13
 */
@Service
@Log4j2
public class MedicalDeptServiceImpl implements MedicalDeptService {

    @Autowired
    MedicalDeptDao medicalDeptDao;


    @Override
    public ArrayList<HashMap> SelectMedicalDeptByOutpatient(Map map) {
       return medicalDeptDao.SelectMedicalByOoutpatient(map);
    }

    @Override
    public ArrayList<HashMap> SelectMedicalDeptSubByid(Integer id) {
       return medicalDeptDao.SelectMedicDeptSub(id);
    }
}
