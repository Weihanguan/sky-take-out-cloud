package com.sky.api.client;

import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("sky-product-service")
public interface ProductClient {

    @GetMapping("/internal/product/dish/{id}")
    Dish getDishById(@PathVariable("id") Long id);

    @GetMapping("/internal/product/setmeal/{id}")
    Setmeal getSetmealById(@PathVariable("id") Long id);

    @GetMapping("/internal/product/dish/overview")
    DishOverViewVO selectDishes();

    @GetMapping("/internal/product/setmeal/overview")
    SetmealOverViewVO selectSetmeals();
}