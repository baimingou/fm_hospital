package com.hospital.wx.Dao;

import com.hospital.wx.pojo.FaceAuth;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午3:09
 */

@Mapper
public interface PatientFaceDao {

    //检查今日挂号是否存在人脸识别
    Integer checkFaceAuthForToday(Map parm);

    //保存人脸验证到数据库
    int insert(FaceAuth faceAuth);
}
