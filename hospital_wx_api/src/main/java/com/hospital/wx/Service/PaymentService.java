package com.hospital.wx.Service;
import cn.felord.payment.wechat.v3.model.ResponseSignVerifyParams;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Map;

public interface PaymentService {


//    createPaymentOrder - 创建微信支付订单
    ObjectNode createPaymentOrder(String outTradeNo, String openId, int total, String desc, String notifyUrl, String timeExpire);

//    - 查询支付结果
    public String searchPaymentResult(String outTradeNo);

//    模拟创建支付订单（用于测试环境）
    ObjectNode mockCreatePaymentOrder(String outTradeNo, String openId, int total, String desc, String notifyUrl, String timeExpire);

//    处理微信支付回调
    Map handleWechatPaymentCallback(ResponseSignVerifyParams params);

}
