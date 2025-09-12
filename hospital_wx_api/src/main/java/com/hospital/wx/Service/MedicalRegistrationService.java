package com.hospital.wx.Service;

import com.hospital.common.utils.PageUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午3:19
 */

public interface MedicalRegistrationService {

    PageUtils selectRegistrationByPage(Map param);

    String checkRegisterCondition(Map parm);

    //患者挂号业务
    HashMap registerMedicalAppointment(Map map);

    //更新付款状态
    void updatePaymentStatus(Map param);

    boolean searchPaymentResult(String outTradeNo);

    HashMap selectRegistrationInfo(Map param);
}
