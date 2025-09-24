package com.example.userservice.process.auth;

import com.example.shared_lib.constants.WhileListing;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.entity.delete.DeletedUser;
import com.example.userservice.entity.user.UserAuth;
import com.example.userservice.handle.EmailHandle;
import com.example.userservice.service.auth.UserAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.example.userservice.enums.auth.LoginStatusEnum.PENDING;
@Service
@Slf4j
public class EmailProcess extends AbstractProcessAuth{
    private final UserAuthService userAuthService;
    private final EmailHandle emailHandle;

    public EmailProcess(UserAuthService userAuthService, EmailHandle emailHandle) {
        this.userAuthService = userAuthService;
        this.emailHandle = emailHandle;
    }

    @Override
    public String getIntent(UserAuth userAuth) throws CustomException {
        if(WhileListing.WHITELISTING.contains(userAuth.getMobile())){
            userAuth.setStatus(PENDING.name());
            log.info("User Auth Details  {}" , userAuth.toString());
            userAuth.setInternalToken("1234");
//            userAuthService.saveAuth(userAuth);
            return userAuth.getCode();
        }
         emailHandle.sendEmail(userAuth);
        return userAuth.getCode();
    }

    @Override
    public String getIntent(DeletedUser deletedUser) {
        return null;
    }
}
