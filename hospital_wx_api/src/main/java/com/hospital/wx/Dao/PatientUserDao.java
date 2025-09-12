package com.hospital.wx.Dao;

import com.hospital.wx.pojo.PatientUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0519-下午6:45
 */
@Mapper
public interface PatientUserDao {
//    查询用户账户id转换为Openid的id
    Integer exittsUserByOpenId(String OpenId);

    HashMap selectUserInfoById(int userId);
    String selectTelById(int userId);
    int InsertPatientUser(PatientUser patiententity);


    //通过UserId查询用户信息
  HashMap SelectOpenIDFrompatientUser(int UserId);
}
