package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.*;
import java.lang.annotation.Retention;
/*
 * 自定义注解，用于识别某个方法需要进行功能字段自动填充
 */


//指定注解只能加在方法上
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    //定义枚举类，用于指定填充数据的操作类
    //数据库操作类型：UPDATE INSERT
    OperationType value();
}
