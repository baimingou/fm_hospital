package com.hospital.wx.Dao;

import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午8:56
 */
@Mapper
public interface DoctorDao {
    HashMap selectDoctorInfoById(int id);

}
