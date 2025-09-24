package com.example.userservice.manager.auth;

import com.example.shared_lib.expections.CustomException;
import com.example.shared_lib.utils.StringUtils;
import com.example.userservice.entity.user.User;
import com.example.userservice.entity.user.UserAuth;
import com.example.userservice.entity.user.UserTokens;
import com.example.userservice.enums.auth.LoginStatusEnum;
import com.example.userservice.service.auth.UserAuthService;
import com.example.userservice.service.auth.UserService;
import com.example.userservice.service.token.UserTokenService;
import com.example.userservice.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
@Component
public class GoogleManager {
    @Value("${google.client.id:-}")
    private String clientId;
    @Value("${google.client.secret:-}")
    private String clientSecret;
    @Value("${google.login.redirect_uri:-}")
    private String redirectUri;

    private final RestTemplate restTemplate;
    private final UserAuthService userAuthService;
    private final UserService userService;
    private final AuthManager authManager;


    public GoogleManager(RestTemplate restTemplate, UserAuthService userAuthService, UserService userService, AuthManager authManager) {
        this.restTemplate = restTemplate;
        this.userAuthService = userAuthService;
        this.userService = userService;
        this.authManager = authManager;

    }

    public Map<String , Object> loginWithGoogle() throws UnsupportedEncodingException {
        UserAuth userAuth = new UserAuth();
        String internalCode =  StringUtils.generateKeyword(12);
        userAuth.setCode(internalCode);
        userAuthService.saveAuth(userAuth);
        String scope = "openid email profile";
        Map<String, Object> req = new HashMap<>();
        String loginUri = "https://accounts.google.com/o/oauth2/v2/auth?client_id=" + clientId + "&redirect_uri=" + redirectUri + "&response_type=code&state=" + internalCode + "&access_type=offline&scope=" + URLEncoder.encode(scope, "UTF-8");
        req.put("loginUri", loginUri);
        req.put("internalCode", internalCode);
        return req;
    }
    public String HandleCallback(String code, String state) throws Exception {
        System.out.println("state:-" + state);
        System.out.println("code:-" + code);

        UserAuth byCode = userAuthService.getByCode(state);

        Object accessToken = null;
        try {
            accessToken = getCallbackToken(code);
            System.out.println("CALLBACK TOKEN : " + accessToken);
        } catch (CustomException e) {
            return "error while getting callback token" + e.getMessage();
        }

        Map userInfo = null;
        try {
            userInfo = getUserInfo(accessToken);
            System.out.println("userInfo : " + userInfo.toString());
        } catch (Exception e) {
            return "error while getting userInfo" + e.getMessage();
        }

        if (!userInfo.isEmpty()) {
            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");
            String picture = (String) userInfo.get("picture");
            System.out.println("UserEmail : " + email);
            System.out.println("UserName : " + name);
            System.out.println("picture : " + picture);


            User user = null;
            Optional<User> byEmail = userService.getUserByEmail(email);
            if (byEmail.isEmpty()) {
              user  = createUser(email, name, picture);
            }else {
              user = byEmail.get();
            }
            authManager.generateAndSaveTokens(user);


                return "user has been logged in successfully";
            } else {

            return "somewent  can't login with google";

        }
    }


    public Object getCallbackToken(String code) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, Object> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("client_id", clientId);
        requestBody.add("client_secret", clientSecret);
        requestBody.add("grant_type", "authorization_code");
        requestBody.add("code", code);
        requestBody.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = null;
        try {
            response = restTemplate.exchange("https://oauth2.googleapis.com/token", HttpMethod.POST, entity, Map.class);
        } catch (Exception e) {
            throw new Exception(e);
        }
        Map responseBody = response.getBody();
        if (responseBody == null) {
            throw new Exception("UnAuthorized");
        }
        Object accessToken = responseBody.get("access_token");
        return accessToken;
    }


    public Map getUserInfo(Object accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<Map> responseBody = restTemplate.exchange("https://www.googleapis.com/oauth2/v3/userinfo", HttpMethod.GET, entity, Map.class);

        return responseBody.getBody();
    }
    public  User  createUser(String email, String name, String picture) throws CustomException {
        if (email == null) {
            throw new CustomException("email is not found");
        }

        if (name == null) {
            throw new CustomException("name is not found");
        }

        if (picture == null) {
            throw new CustomException("profile picture is missing");
        }


        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setProfileUrl(picture);
        user.setStatus(LoginStatusEnum.VERIFIED.name());
        userService.saveUser(user);

        return user;
    }

}
