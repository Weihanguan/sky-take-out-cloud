package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrdersMapper {
    void updateOrders(Orders orders);

    OrderStatisticsVO getStatisticsOrders();

    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);
    /**
     * 订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> findOrders(OrdersPageQueryDTO ordersPageQueryDTO);
}
