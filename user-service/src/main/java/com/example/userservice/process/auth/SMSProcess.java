package com.example.userservice.process.auth;

import com.example.shared_lib.constants.WhileListing;
import com.example.userservice.entity.delete.DeletedUser;
import com.example.userservice.entity.user.UserAuth;
import com.example.userservice.handle.SmsHandle;
import com.example.userservice.service.auth.UserAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.example.userservice.enums.auth.LoginStatusEnum.PENDING;

@Service
@Slf4j
public class SMSProcess extends AbstractProcessAuth{
    private final UserAuthService userAuthService;
    private final SmsHandle smsHandle;
    public SMSProcess(UserAuthService userAuthService, SmsHandle smsHandle) {
        this.userAuthService = userAuthService;
        this.smsHandle = smsHandle;
    }

    @Override
    public String getIntent(UserAuth userAuth) {
        log.info("get intent with :{}",userAuth.getCode());
        if(WhileListing.WHITELISTING.contains(userAuth.getMobile())){
            userAuth.setStatus(PENDING.name());
            userAuthService.saveAuth(userAuth);
            return userAuth.getCode();
        }
//        ProviderResponseDto responseDto = smsHandle.sendSMS(userAuth);
//        if(responseDto.getStatus().equals("SUCCESS")){
//            userAuth.setProviderId(responseDto.getProviderId());
//            userAuth.setStatus(PENDING.name());
//            userAuthService.saveAuth(userAuth);
//        }else{
//            throw new CustomException(HttpStatus.BAD_GATEWAY,"SEND SMS FAILED");
//        }
        return userAuth.getCode();
    }

    @Override
    public String getIntent(DeletedUser deletedUser) {
        return null;
    }
}
