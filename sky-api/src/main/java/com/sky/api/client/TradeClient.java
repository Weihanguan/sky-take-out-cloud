package com.sky.api.client;

import com.sky.dto.GoodsSalesDTO;
import com.sky.vo.OrderOverViewVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@FeignClient("sky-trade-service")
public interface TradeClient {
    @PutMapping("/internal/order/paySuccess/{outTradeNo}")
    void paySuccess(@PathVariable("outTradeNo") String outTradeNo);

    @PostMapping("/internal/order/sumByMap")
    Double sumByMap(@RequestBody Map<String, Object> map);

    @PostMapping("/internal/order/countByMap")
    Integer countByMap(@RequestBody Map<String, Object> map);

    @GetMapping("/internal/order/salesTop10")
    List<GoodsSalesDTO> getSalesTop10(
            @RequestParam("begin") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime begin,
            @RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end);

    @GetMapping("/internal/order/overview")
    OrderOverViewVO selectOrders();
}
