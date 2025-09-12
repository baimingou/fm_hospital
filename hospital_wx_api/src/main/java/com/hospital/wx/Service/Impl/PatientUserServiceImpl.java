package com.hospital.wx.Service.Impl;


import cn.dev33.satoken.stp.StpUtil;
import com.hospital.common.utils.WxAppUtil;
import com.hospital.wx.Dao.PatientInfoDao;
import com.hospital.wx.Dao.PatientUserDao;
import com.hospital.wx.Service.PatientUserService;
import com.hospital.wx.pojo.PatientUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0519-下午8:59
 */
@Service
public class PatientUserServiceImpl implements PatientUserService {

    private static final Logger log = LoggerFactory.getLogger(PatientUserServiceImpl.class);
    @Autowired
    PatientUserDao patientUserDao;
    @Autowired
    WxAppUtil wxAppUtil;

    @Autowired
    PatientInfoDao patientInfoDaol;
    @Override
    @Transactional
    public Map<String, Object> loginOrRegister(String code, String nickname, String photot, String sex) {
//        获取OpenId
        String OpenId= wxAppUtil.getOpenId(code);
        Integer id = patientUserDao.exittsUserByOpenId(OpenId);
//        如果为null说明没有这个数据，为空跳转到注册
        if (id==null) {
            id= registerNewUser(OpenId, nickname, photot, sex);
            return buildResultMap("注册成功",id);
        }

//        用户已经存在
        else {
            return buildResultMap("登陆成功",id);
        }
    }

    @Override
    public HashMap selectUserInfoById(int userId) {

        HashMap map = patientUserDao.selectUserInfoById(userId);
        String tel = patientUserDao.selectTelById(userId);
        map.put("tel", tel);
        return map;
    }


    private Integer registerNewUser(String openId, String nickname, String photot, String sex) {
        PatientUser patientUser = new PatientUser();
        patientUser.setOpenId(openId);
        patientUser.setNickname(nickname);
        patientUser.setPhoto(photot);
        patientUser.setSex(sex);
        patientUser.setStatus((byte) 1);
        int id = patientUserDao.InsertPatientUser(patientUser);
        return id;
    }
    private Map<String,Object> buildResultMap(String msg,Integer id){
        HashMap<String,Object> result=new HashMap<>();
        result.put("msg",msg);
        result.put("id",id);
        String tel = patientInfoDaol.selectTelById(id);
        if (tel!=null&&tel.length()>0){
            result.put("tel",tel);
        }
        return result;
    }
}
