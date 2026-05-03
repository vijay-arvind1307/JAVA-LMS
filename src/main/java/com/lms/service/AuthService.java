package com.lms.service;

import com.lms.exception.DuplicateUserException;
import com.lms.exception.InvalidLoginException;
import com.lms.model.*;
import com.lms.repository.StudentRepository;
import com.lms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired private UserRepository    userRepository;
    @Autowired private StudentRepository studentRepository;

    @Transactional
    public User register(User user) {
        if (userRepository.existsById(user.getUserId())) {
            throw new DuplicateUserException(
                "User with ID " + user.getUserId() + " already exists.");
        }
        if (user instanceof Student s) {
            Progress p = new Progress(s.getUserId());
            s.setProgress(p);
            return studentRepository.save(s);
        }
        return userRepository.save(user);
    }

    public User login(Long id, String password) {
        return userRepository.findByUserIdAndPassword(id, password)
            .orElseThrow(() -> new InvalidLoginException("Invalid ID or password."));
    }
}
