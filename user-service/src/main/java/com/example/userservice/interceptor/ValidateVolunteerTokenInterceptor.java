package com.example.userservice.interceptor;

import com.example.shared_lib.dtos.ApiResponseDto;
import com.example.userservice.entity.user.User;
import com.example.userservice.entity.user.UserTokens;
import com.example.userservice.service.auth.UserService;
import com.example.userservice.service.token.UserTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

import static com.example.shared_lib.constants.ErrorConstant.UNAUTHORIZED;


@Slf4j
@Component
public class ValidateVolunteerTokenInterceptor implements HandlerInterceptor {

  private final UserTokenService userTokenService;
  private final UserService userService;

  public ValidateVolunteerTokenInterceptor(UserTokenService userTokenService, UserService userService) {
    this.userTokenService = userTokenService;
    this.userService = userService;
  }

  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler) throws Exception {
    log.info("Pre handle Interceptor of ValidateTokenInterceptor for token {}", request.getHeader("token"));
    String token = request.getHeader("token");

    try {
      if (ObjectUtils.isEmpty(token)) {
        InterceptorRequestWrapper interceptorRequestWrapper = new InterceptorRequestWrapper(request);
        log.error("Token Value is Blank or Empty for request {}", interceptorRequestWrapper.getRequestURI());
        sendFailureResponse(response, UNAUTHORIZED);
        return false;
      } else {
        log.info("token found: {}", token);
        try {
          UserTokens userTokens = userTokenService.checkToken(token);
          Optional<User> users = userService.getUserByUserId(userTokens.getUserId());
          System.out.println("USERS GOT: " + users);
          if(users.isEmpty()){
            log.info("auth not found error for {}", token);
            sendFailureResponse(response, UNAUTHORIZED);
            return false;
          }
          request.setAttribute("userTokens",userTokens);
          request.setAttribute("user", users.get());

        } catch (Exception ue) {
          log.info("{} error for {}", ue, token);
          sendFailureResponse(response, UNAUTHORIZED);
          return false;
        }
        return true;
      }
    } catch (Throwable th) {
      log.error("Exception occurred in Pre handle Interceptor ValidateTokenInterceptor {}", th);
    }
    sendFailureResponse(response, UNAUTHORIZED);
    return false;
  }


  private void sendFailureResponse(HttpServletResponse response, String responseCode) throws IOException {
    response.setStatus(Integer.parseInt(responseCode));
    ApiResponseDto responseDto = new ApiResponseDto();
    responseDto.setStatusCode(401);
    ObjectMapper mapper = new ObjectMapper();
    response.getWriter().write(mapper.writeValueAsString(responseDto));
    response.flushBuffer();
  }
}
