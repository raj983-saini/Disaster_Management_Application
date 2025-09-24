package com.example.userservice.service.token;



import com.example.shared_lib.expections.CustomException;
import com.example.userservice.daos.token.UserTokensDao;
import com.example.userservice.entity.user.UserTokens;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserTokenService {

    private final UserTokensDao userTokensDao;


    public UserTokenService(UserTokensDao userTokensDao) {
        this.userTokensDao = userTokensDao;
    }

    public UserTokens checkToken(String token) throws CustomException {
        Optional<UserTokens> userTokensOptional = userTokensDao.findFirstByAccessToken(token);
        if (userTokensOptional.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "token not present!");
        }
        UserTokens userTokens = userTokensOptional.get();

        if (LocalDateTime.now().isAfter(userTokens.getAccessTokenExpiration())){
            throw new CustomException(HttpStatus.BAD_REQUEST, "Something went wrong !");
        }
        return userTokens;
    }

    public UserTokens saveToken(UserTokens userTokens) {
        return userTokensDao.save(userTokens);
    }

    public UserTokens getRefreshToken(String refreshToken) throws CustomException {
        Optional<UserTokens> userTokensOptional = userTokensDao.findByRefreshTokenAndStatus(refreshToken,"VERIFIED");
        if (userTokensOptional.isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "token not present!");
        }
        UserTokens userTokens = userTokensOptional.get();

        if (LocalDateTime.now().isAfter(userTokens.getRefreshTokenExpiration())){
            throw new CustomException(HttpStatus.BAD_REQUEST, "refresh token expired!");
        }
        return userTokens;
    }



}
