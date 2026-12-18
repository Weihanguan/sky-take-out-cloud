package com.sky.pay.internal;

import com.alibaba.fastjson.JSONObject;
import com.sky.exception.OrderBusinessException;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/internal/pay")
public class PayInternalController {

    @Autowired
    private WeChatPayUtil weChatPayUtil;

    @PostMapping("/wechat")
    public OrderPaymentVO pay(@RequestParam("orderNum") String orderNum,
                       @RequestParam("total") BigDecimal total,
                       @RequestParam("description") String description,
                       @RequestParam("openid") String openid) throws Exception {
        // 调用微信支付接口，生成预支付交易单
        JSONObject jsonObject = weChatPayUtil.pay(orderNum, total, description, openid);

        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }

        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));
        return vo;
    }


    @PostMapping("/refund")
    public String refund(@RequestParam("outTradeNo") String outTradeNo,
                  @RequestParam("outRefundNo") String outRefundNo,
                  @RequestParam("refund") BigDecimal refund,
                  @RequestParam("total") BigDecimal total) throws Exception{
        return weChatPayUtil.refund(outTradeNo, outRefundNo, refund, total);
    }

}
