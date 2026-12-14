package com.sky.mapper;


import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Map;

@Mapper
public interface WorkSpaceMapper {

    /**
     * 查询订单管理数据
     * @return OrderOverViewVO
     */
    @Select("select " +
            "count(*) allOrders, " +
            "sum(case when status = 2 then 1 else 0 end) waitingOrders, " +
            "sum(case when status = 4 then 1 else 0 end) deliveredOrders, " +
            "sum(case when status = 5 then 1 else 0 end) completedOrders, " +
            "sum(case when status = 6 then 1 else 0 end) cancelledOrders " +
            "from orders")
    OrderOverViewVO selectOrders();

    /**
     * 查询菜品总览
     * @return DishOverViewVO
     */
    @Select("select " +
            "sum(case when status = 1 then 1 else 0 end) sold, " +
            "sum(case when status = 0 then 1 else 0 end) discontinued "+
            "from dish")
    DishOverViewVO selectDishes();

    /**
     * 查询套餐总览
     * @return SetmealOverViewVO
     */
    @Select("select " +
            "sum(case when status = 1 then 1 else 0 end) sold, " +
            "sum(case when status = 0 then 1 else 0 end) discontinued "+
            "from setmeal")
    SetmealOverViewVO selectSetmeals();

    /**
     * 查询今日新增用户 select count(*) from user where create_time between #{begin} and #{end}
     * @return BusinessDataVO
     */
    @Select("select count(*) from user " +
            "where create_time between #{begin} and #{end}")
    Integer selectNewUsers(LocalDateTime begin, LocalDateTime end);

    /**
     * 查询今日订单表 1.订单总量 2.有限订单量 3.营业额
     * @param begin
     * @param end
     * @return
     */
    @Select("select " +
            "count(*) totalOrderCount, " +  // 订单总量
            "sum(status = 5) validOrderCount, " +  // 有效订单量
            "sum(case when status = 5 then amount else 0 end) turnover " +  // 营业额
            "from orders " +
            "where order_time between #{begin} and #{end}")
    Map<String, Object> selectOrderToTotal(@Param("begin") LocalDateTime begin, @Param("end") LocalDateTime end);
}
