package com.example.userservice.service.auth;


import com.example.shared_lib.constants.ErrorMessages;
import com.example.shared_lib.expections.CustomException;
import com.example.userservice.daos.user.UserAuthDao;
import com.example.userservice.entity.user.UserAuth;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class UserAuthService {
    private final UserAuthDao userAuthDao;

    public UserAuthService(UserAuthDao userAuthDao) {
        this.userAuthDao = userAuthDao;
    }

    public UserAuth getByCode(String code) throws CustomException {
        return userAuthDao.findByCodeOrderByCreatedAtDesc(code).orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorMessages.SOMETHING_WENT_WRONG, "internalCode not found"));
    }

    public UserAuth getByInternalToken(String internalToken) throws CustomException {
        return userAuthDao.findByInternalToken(internalToken).orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorMessages.SOMETHING_WENT_WRONG, "Internal Token not found"));
    }

    public Long getCountByMobile(String mobile){
        return userAuthDao.getCountUserAuthByMobile(mobile);
    }

    public UserAuth saveAuth(UserAuth userAuth){
        return userAuthDao.save(userAuth);
    }



}
