package kh.edu.istad.restapi.service;

import kh.edu.istad.restapi.dto.UserAddDto;
import kh.edu.istad.restapi.dto.UserCountDto;
import kh.edu.istad.restapi.dto.UserDto;
import kh.edu.istad.restapi.dto.UserUpdateDto;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserDto updateById(UUID id, UserUpdateDto userUpdateDto);

    // Define business logic
    void deleteById(UUID id);


    // 0. What is your logic?
    // 1. Return type តើត្រូវប្រគល់ទិន្នន័យអ្វីត្រឡប់មកវិញ?
    // 2. Parameter type
    UserDto getById(UUID id);

    UserDto addNew(UserAddDto userAddDto);

    List<UserDto> getAll();

    UserCountDto count();

}
