package com.sky.trade.internal;


import com.sky.dto.GoodsSalesDTO;
import com.sky.trade.mapper.OrderMapper;
import com.sky.trade.service.OrderService;
import com.sky.vo.OrderOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/order")
public class TradeInternalController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderMapper orderMapper;

    @PutMapping("/paySuccess/{outTradeNo}")
    public void paySuccess(@PathVariable("outTradeNo") String outTradeNo) {
        orderService.paySuccess(outTradeNo);
    }

    @PostMapping("/sumByMap")
    public Double sumByMap(@RequestBody Map<String, Object> map) {
        return orderMapper.sumByMap(map);
    }

    @PostMapping("/countByMap")
    public Integer countByMap(@RequestBody Map<String, Object> map) {
        return orderMapper.countByMap(map);
    }

    @GetMapping("/salesTop10")
    public List<GoodsSalesDTO> getSalesTop10(
            @RequestParam("begin") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime begin,
            @RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        return orderMapper.getSalesTop10(begin, end);
    }

    @GetMapping("/overview")
    public OrderOverViewVO selectOrders() {
        return orderMapper.selectOrders();
    }
}
