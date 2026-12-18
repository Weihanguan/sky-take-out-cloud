package com.sky.api.client;

import com.sky.entity.AddressBook;
import com.sky.entity.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("sky-user-service")
public interface UserClient {
    @GetMapping("/internal/user/addressBook/{id}")
    public AddressBook getAddressBook(@PathVariable("id") Long id);

    @GetMapping("/internal/user/{id}")
    public User getUser(@PathVariable("id") Long id);
}
