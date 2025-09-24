package com.example.userservice.service.auth;


import com.example.userservice.daos.user.DeleteUserDao;
import com.example.userservice.daos.user.UserDao;
import com.example.userservice.entity.user.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserDao userDao;
    private final DeleteUserDao deleteUserDao;

    public UserService(UserDao userDao, DeleteUserDao deleteUserDao) {
        this.userDao = userDao;
        this.deleteUserDao = deleteUserDao;
    }

    public Optional<User> getUserByEmail(String email) {
        return userDao.findByEmail(email);
    }
    public User getUserByMobile(String mobile) {
        return userDao.findByMobile(mobile);
    }
    public User getUserByMobileAndNotDeleted(String mobile) {
        return userDao.findByMobileAndIsDeletedNotTrue(mobile);
    }
    public List<User> getUserByMobileAndDeleted(String mobile) {
        return userDao.findByMobileAndIsDeletedTrue(mobile);
    }
    public Optional<User> getUserByUserId(Long userId) {
        return userDao.findById(userId);
    }
    public  boolean isUserBlackListed(String mobileNo) {
        return  userDao.existsByMobileAndIsBlacklistedTrue(mobileNo);
    }
    public void saveUser(User user) {
        userDao.save(user);
    }
}