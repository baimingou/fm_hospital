package com.hospital.wx.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午3:19
 */

public interface MedicalRegistrationService {


    String checkRegisterCondition(Map parm);

    //患者挂号业务
    HashMap registerMedicalAppointment(Map map);

    //更新付款状态
    void updatePaymentStatus(Map param);
}
