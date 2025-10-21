package com.example.userservice.controller.auth;

import com.example.userservice.enums.user.UserRole;
import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.dtos.intent.IntentDto;
import com.example.userservice.dtos.intent.UserCreateDto;
import com.example.userservice.dtos.intent.VerifyOtpRequest;
import com.example.userservice.entity.user.User;
import com.example.userservice.manager.auth.AuthManager;
import com.example.userservice.manager.auth.GoogleManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthManager authManager;
    private final GoogleManager googleManager;

    public AuthController(AuthManager authManager, GoogleManager googleManager) {
        this.authManager = authManager;
        this.googleManager = googleManager;
    }
//
//    @GetMapping("/auth")
//    public ResponseEntity<Map<String, Object>> userInfo(@AuthenticationPrincipal OAuth2User auth) {
//        Map<String, Object> response = new HashMap<>();
//        response.put("name", auth.getAttribute("name"));
//        response.put("email", auth.getAttribute("email"));
//        response.put("picture", auth.getAttribute("picture"));
//        return ResponseEntity.ok(response);
//    }

//    @GetMapping("/auth")
//    public ResponseEntity<Map<String, Object>> auth(@AuthenticationPrincipal OAuth2User principal) {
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
    public ResponseEntity<ApiResponseDto> intent(@RequestBody IntentDto intentDto) throws Exception {
        return ResponseEntity.ok(ApiResponseDto.success(authManager.getIntent(intentDto)));
  }
    @PostMapping(value = "/verify-otp")
    public ResponseEntity<ApiResponseDto> verifyotp(@RequestBody VerifyOtpRequest verifyOtpDto) throws Exception {
        try {
            return ResponseEntity.ok(ApiResponseDto.success(authManager.verifyOtp(verifyOtpDto)));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponseDto.error("Something wrong",authManager.verifyOtp(verifyOtpDto)));
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponseDto> updateUser(@RequestBody UserCreateDto userCreateDto ){
        return ResponseEntity.ok(ApiResponseDto.success(authManager.updateUser(userCreateDto,userCreateDto.getUserId())));
    }
   @PutMapping("/update-role")
    public ResponseEntity<ApiResponseDto> updateUserRole(@RequestParam UserRole role , @RequestParam Long userId){
        return ResponseEntity.ok(ApiResponseDto.success(authManager.updateUserRole(role,userId)));
    }

}
