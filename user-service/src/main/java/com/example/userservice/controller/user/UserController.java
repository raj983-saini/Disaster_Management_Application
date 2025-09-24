package com.example.userservice.controller.user;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.intent.IntentDto;
import com.example.userservice.dtos.intent.UserCreateDto;
import com.example.userservice.dtos.intent.VerifyOtpRequest;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.auth.AuthManager;
import com.example.userservice.manager.auth.GoogleManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final AuthManager authManager;
    private final GoogleManager googleManager;

    public UserController(AuthManager authManager, GoogleManager googleManager) {
        this.authManager = authManager;
        this.googleManager = googleManager;
    }
//
//    @GetMapping("/user")
//    public ResponseEntity<Map<String, Object>> userInfo(@AuthenticationPrincipal OAuth2User user) {
//        Map<String, Object> response = new HashMap<>();
//        response.put("name", user.getAttribute("name"));
//        response.put("email", user.getAttribute("email"));
//        response.put("picture", user.getAttribute("picture"));
//        return ResponseEntity.ok(response);
//    }

//    @GetMapping("/user")
//    public ResponseEntity<Map<String, Object>> user(@AuthenticationPrincipal OAuth2User principal) {
//        return ResponseEntity.ok(principal.getAttributes());
//    }

    @GetMapping("/google-url")
    public ResponseEntity<?> loginWithGoogle() throws UnsupportedEncodingException {
        return  ResponseEntity.ok(googleManager.loginWithGoogle());
    }
    @PostMapping("/google/callback")
    public ResponseEntity<String> handleGoogleCallback(@RequestBody Map<String, String> payload) throws Exception {
        String code = payload.get("code");
        String state = payload.get("state");
        String result = googleManager.HandleCallback(code, state);
        return ResponseEntity.ok(result);
    }

  @PostMapping("/create")
    public ResponseEntity<?> intent(@RequestBody IntentDto intentDto) throws Exception {
        return ResponseEntity.ok(authManager.getIntent(intentDto));
  }
    @PostMapping(value = "/verify/otp")
    public ResponseEntity<ApiResponseDto> verifyotp(@RequestBody VerifyOtpRequest verifyOtpDto) throws Exception {
        try {
            return ResponseEntity.ok(ApiResponseDto.success(authManager.verifyOtp(verifyOtpDto)));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponseDto.error("Something wrong",authManager.verifyOtp(verifyOtpDto)));
        }
    }
    @GetMapping("/profile")
    public  ResponseEntity<ApiResponseDto> getUser(@RequestAttribute User user) throws CustomException {
        return ResponseEntity.ok(ApiResponseDto.success(authManager.getUserById(user.getId())));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponseDto> updateUser(@RequestBody UserCreateDto userCreateDto , @RequestAttribute User user){
        return ResponseEntity.ok(ApiResponseDto.success(authManager.updateUser(userCreateDto,user.getId())));
    }

}
