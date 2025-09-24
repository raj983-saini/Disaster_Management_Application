package com.example.userservice.handle;

import com.example.shared_lib.dtos.ProviderResponseDto;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.entity.user.UserAuth;
import com.example.userservice.service.auth.UserAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class EmailHandle {
    private final JavaMailSender javaMailSender;
    private final UserAuthService userAuthService;

    public EmailHandle(JavaMailSender javaMailSender, UserAuthService userAuthService) {
        this.javaMailSender = javaMailSender;
        this.userAuthService = userAuthService;
    }

    public String sendEmail(UserAuth userAuth) throws CustomException {
//        Long checkUserAuth = userAuthService.getCountByMobile(userAuth.getMobile());
//        log.info("check user auth count: {}", checkUserAuth);
//        if(checkUserAuth >= 10L){
//            throw new CustomException(HttpStatus.BAD_REQUEST, "Too Many Requests!");
//        }
        String message = "<#> "+userAuth.getInternalToken()+" is your  sign in OTP. Don't share it with anyone. :";
        log.info("message :{}",message);
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(userAuth.getEmail());
            mailMessage.setSubject("Your OTP Code"); // Fixed quotes
            mailMessage.setText(message);
            mailMessage.setFrom("raj983saini@gmail.com");

            javaMailSender.send(mailMessage);
            log.info("Email sent successfully to {}", userAuth.getEmail());
            return "SUCCESS";

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", userAuth.getEmail(), e.getMessage(), e);
            throw new CustomException(HttpStatus.UNPROCESSABLE_ENTITY, "failed to send mail", e.getMessage());
        }


}

}
