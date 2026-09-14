package com.yse.dev.admin;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.yse.dev.admin.Entity.Admin;
import com.yse.dev.admin.Entity.AdminRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;

    @Override
    public void run(String... args) {

        if (!adminRepository.existsByUsername("admin")) {

            Admin admin = new Admin();

            admin.setUsername("admin");
            admin.setPassword("admin1234");

            adminRepository.save(admin);

            System.out.println("관리자 계정이 생성되었습니다.");
        }
    }
}