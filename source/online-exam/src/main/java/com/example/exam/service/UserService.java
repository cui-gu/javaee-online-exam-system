package com.example.exam.service;

import com.example.exam.domain.Role;
import com.example.exam.domain.StudentProfile;
import com.example.exam.domain.UserAccount;
import com.example.exam.mapper.StudentProfileMapper;
import com.example.exam.mapper.UserAccountMapper;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserAccountMapper userAccountMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    public UserService(UserAccountMapper userAccountMapper,
                       StudentProfileMapper studentProfileMapper) {
        this.userAccountMapper = userAccountMapper;
        this.studentProfileMapper = studentProfileMapper;
    }

    public UserAccount login(String username, String rawPassword) {
        System.out.println("--- UserService.login ---");
        System.out.println("Username: " + username);
        System.out.println("Raw password length: " + (rawPassword != null ? rawPassword.length() : 0));
        
        try {
            System.out.println("Querying database for username: " + username);
            UserAccount account = userAccountMapper.findByUsername(username);
            
            if (account == null) {
                System.out.println("User not found in database");
                return null;
            }
            
            System.out.println("User found:");
            System.out.println("  - ID: " + account.getId());
            System.out.println("  - Username: " + account.getUsername());
            System.out.println("  - Role: " + account.getRole());
            System.out.println("  - Status: " + account.getStatus());
            System.out.println("  - Password hash length: " + (account.getPasswordHash() != null ? account.getPasswordHash().length() : 0));
            System.out.println("  - Password hash: " + (account.getPasswordHash() != null ? account.getPasswordHash() : "null"));
            
            if (account.getStatus() == 0) {
                System.out.println("User account is disabled (status = 0)");
                return null;
            }
            
            System.out.println("Checking password...");
            boolean passwordMatches = passwordEncoder.matches(rawPassword, account.getPasswordHash());
            System.out.println("Password matches: " + passwordMatches);
            
            if (passwordMatches) {
                System.out.println("Login successful");
                return account;
            } else {
                System.out.println("Password does not match");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("ERROR in UserService.login:");
            e.printStackTrace();
            return null;
        }
    }

    @Transactional
    public void registerStudent(String username, String rawPassword, StudentProfile profile) {
        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(rawPassword));
        account.setRole(Role.STUDENT);
        userAccountMapper.insert(account);
        profile.setUserId(account.getId());
        studentProfileMapper.insert(profile);
    }
}
