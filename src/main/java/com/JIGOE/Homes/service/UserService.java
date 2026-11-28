package com.JIGOE.Homes.service;

import com.JIGOE.Homes.dao.UserDao;
import com.JIGOE.Homes.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService   {
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;


    public void registerUser(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDao.save(user);
    }
}
