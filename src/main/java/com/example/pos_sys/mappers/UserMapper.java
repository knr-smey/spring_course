package com.example.pos_sys.mappers;

import org.springframework.stereotype.Component;

import com.example.pos_sys.dtos.users.RegisterRequestDTO;
import com.example.pos_sys.models.Users;

@Component
public class UserMapper {

    public Users toEntity(RegisterRequestDTO dto) {
        Users user = new Users();
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setRoles("cashier");
        return user;
    }

}
