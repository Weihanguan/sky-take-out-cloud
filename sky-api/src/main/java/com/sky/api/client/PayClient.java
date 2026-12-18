package com.sky.api.client;

import com.sky.vo.OrderPaymentVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient("sky-pay-service")
public interface PayClient {

    @PostMapping("/internal/pay/wechat")
    OrderPaymentVO pay(@RequestParam("orderNum") String orderNum,
                       @RequestParam("total") BigDecimal total,
                       @RequestParam("description") String description,
                       @RequestParam("openid") String openid);

    @PostMapping("/internal/pay/refund")
    String refund(@RequestParam("outTradeNo") String outTradeNo,
                  @RequestParam("outRefundNo") String outRefundNo,
                  @RequestParam("refund") BigDecimal refund,
                  @RequestParam("total") BigDecimal total);
}
