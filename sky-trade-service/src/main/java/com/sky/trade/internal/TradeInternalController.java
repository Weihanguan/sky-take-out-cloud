package com.sky.trade.internal;


import com.sky.trade.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/order")
public class TradeInternalController {
    @Autowired
    private OrderService orderService;

    @PutMapping("/paySuccess/{outTradeNo}")
    public void paySuccess(@PathVariable("outTradeNo") String outTradeNo) {
        orderService.paySuccess(outTradeNo);
    }
}
