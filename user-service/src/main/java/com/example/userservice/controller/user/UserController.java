package com.example.userservice.controller.user;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.auth.AuthManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class UserController {
    private final AuthManager authManager;

    public UserController(AuthManager authManager) {
        this.authManager = authManager;
    }


    @GetMapping("/profile")
    public ResponseEntity<ApiResponseDto> getUser(@RequestAttribute User user) throws CustomException {
        return ResponseEntity.ok(ApiResponseDto.success(authManager.getUserById(user.getId())));
    }
}
