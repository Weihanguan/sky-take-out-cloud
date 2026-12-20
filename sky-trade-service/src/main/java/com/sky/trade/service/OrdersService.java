package com.sky.trade.service;


import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Param;

public interface OrdersService {
    /**
     * 取消订单
     * @param ordersCancelDTO
     * @return
     */
    void cancel(OrdersCancelDTO ordersCancelDTO) throws Exception;

    /**
     * 各个状态的订单数量统计
     * @return
     */
    OrderStatisticsVO statisticsOrders();

    /**
     * 完成订单
     * @param id
     * @return
     */
    void complete(@Param("id") Long id);

    /**
     * 拒单
     * @param ordersRejectionDTO
     * @return
     */
    void reject(OrdersRejectionDTO ordersRejectionDTO) throws Exception;

    /**
     * 接单
     * @param id
     */
    void confirm(@Param("id") Long id);

    /**
     * 派送订单
     * @param id
     * @return
     */
    void delivery(@Param("id") Long id);

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    OrderVO findDetails(@Param("id") Long id);

    /**
     * 订单查询
     *
     * @param ordersPageQueryDTO
     * @return
     */
    PageResult findOrders(@Param("ordersPageQueryDTO") OrdersPageQueryDTO ordersPageQueryDTO);
}
