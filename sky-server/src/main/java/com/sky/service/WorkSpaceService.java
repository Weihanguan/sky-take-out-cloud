package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface WorkSpaceService {

    /**
     * @return OrderOverViewVO
     */
    OrderOverViewVO getOverviewOrders();

    /**
     * 查询菜品总览
     * @return DishOverViewVO
     */
    DishOverViewVO getDishOverViewVO();

    /**
     * 查询套餐总览
     * @return SetmealOverViewVO
     */
    SetmealOverViewVO getSetmealsOverview();

    /**
     * 查询今日运营数据
     * @return BusinessDataVO
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);
}
