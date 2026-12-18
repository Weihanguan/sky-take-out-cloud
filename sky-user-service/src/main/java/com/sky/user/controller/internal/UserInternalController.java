package com.sky.user.controller.internal;

import com.sky.entity.AddressBook;
import com.sky.entity.User;
import com.sky.user.mapper.AddressBookMapper;
import com.sky.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/user")
public class UserInternalController {

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/addressBook/{id}")
    public AddressBook getAddressBook(@PathVariable("id") Long id) {
        return addressBookMapper.getById(id);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") Long id) {
        return userMapper.getById(id);
    }

}
