package com.hospital.wx.Dao;
import com.hospital.wx.pojo.PatientUserInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.HashMap;
import java.util.Map;

@Mapper
public interface PatientInfoDao {
    String selectTelById(int userId);

    void InsertPatientInfo(PatientUserInfo patientUserInfo);

//    就诊卡信息查询
        HashMap selectPatientUserInfoByuserId(Integer UserId);

   int  update(PatientUserInfo patientUserIfo);

   //更具用户id查找用户
    Integer selectPatientInfoById(Integer id);

    //检查是否存在人脸数据
    Boolean existsFaceModel(int UserId);

    //查询患者的用户信息id
    Integer selectIdByUserId(int userId);

    //根据user_id查询患者的详细信息
//    HashMap selectPatientUserInfoByUserId(int userId);

    //更新人脸验证信息
    void updateExistFaceModel(Map param);
}
