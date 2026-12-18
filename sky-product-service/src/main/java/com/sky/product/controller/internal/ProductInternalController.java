package com.sky.product.controller.internal;

import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.product.mapper.DishMapper;
import com.sky.product.mapper.SetmealMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/product")
public class ProductInternalController {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    @GetMapping("/dish/{id}")
    public Dish getDishById(@PathVariable("id") Long id) {
        return dishMapper.getById(id);
    }

    @GetMapping("/setmeal/{id}")
    public Setmeal getSetmealById(@PathVariable("id") Long id) {
        return setmealMapper.getById(id);
    }
}
