package com.sky.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient("sky-trade-service")
public interface TradeClient {
    @PutMapping("/internal/order/paySuccess/{outTradeNo}")
    void paySuccess(@PathVariable("outTradeNo") String outTradeNo);
}
