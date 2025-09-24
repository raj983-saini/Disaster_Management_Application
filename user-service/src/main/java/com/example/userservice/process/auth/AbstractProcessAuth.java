package com.example.userservice.process.auth;

import com.example.shared_lib.expections.CustomException;
import com.example.userservice.entity.delete.DeletedUser;
import com.example.userservice.entity.user.UserAuth;
import org.springframework.stereotype.Component;

@Component
public  abstract  class AbstractProcessAuth {
    public abstract String getIntent(UserAuth  userAuth) throws CustomException;
    public abstract String getIntent(DeletedUser deletedUser);
//    public abstract void handleCallback(CallBackDto callBackDto) throws CustomException;
}
