package com.example.userservice.process.auth;

import com.example.userservice.entity.delete.DeletedUser;
import com.example.userservice.entity.user.UserAuth;
import org.springframework.stereotype.Service;

@Service
public class GoogleProcess extends AbstractProcessAuth{
    @Override
    public String getIntent(UserAuth userAuth) {
        return null;
    }

    @Override
    public String getIntent(DeletedUser deletedUser) {
        return null;
    }
}
