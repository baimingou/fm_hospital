package com.hospital.hms.service.Impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.MD5;
import com.hospital.hms.dao.UserDao;
import com.hospital.hms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Oauthor zms
 * Ocreate 2025- 0508-下午10:51
 */
@Service
public class UserServiceImpl implements UserService {
    private static final int PREFIX_LENGTH =6 ;// 从MD5哈希中获取的前缀长度
    private static final int SUFFIX_LENGTH =3;// 从MD5哈希中获取的后缀长度
    @Autowired
    UserDao userDao;

    @Override
    public Integer userlogin(HashMap map) {
        String username = (String) map.get("username");
        String password=(String) map.get("password");
//        对用户获取的密码进行加密
            password=encryptpassword(username,password);
            //再把密码存进map中
        System.out.println("密码为："+password);
          map.put("password",password);
        return userDao.login(map);
    }
    @Override
    public Set<String> selectUserPrivileges(Integer userId) {
        return userDao.selectUserPrivileges(userId);
    }

    @Override
    public int updateUserPassword(Map map) {

            return userDao.updateUserPassword(map);
    }


    //MD5进行加密
        public String encryptpassword(String username,String password ){
            // 创建MD5实例来进行加密
            MD5 md5 = MD5.create();
            // 使用MD5对用户名进行加密生成哈希字符串
            String temp = md5.digestHex(username);
            // 从MD5结果中提取出前缀部分（前6个字符）
            String tempStart = StrUtil.subWithLength(temp, 0, PREFIX_LENGTH);
            // 从MD5结果中提取出后缀部分（最后3个字符）
            String tempEnd = StrUtil.subSuf(temp, temp.length() - SUFFIX_LENGTH);
            // 将前缀、密码和后缀拼接起来，并对拼接结果进行MD5加密
            return md5.digestHex(tempStart + password + tempEnd);
        }
}
