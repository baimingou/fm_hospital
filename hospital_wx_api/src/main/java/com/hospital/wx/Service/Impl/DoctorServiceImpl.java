package com.hospital.wx.Service.Impl;

import com.hospital.wx.Dao.DoctorDao;
import com.hospital.wx.Service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午8:58
 */
@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    DoctorDao doctorDao;
    @Override
    public HashMap selectDoctorInfoById(int id) {
        return doctorDao.selectDoctorInfoById(id);
    }
}
