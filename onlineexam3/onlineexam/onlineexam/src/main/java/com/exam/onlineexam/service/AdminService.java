package com.exam.onlineexam.service;

import com.exam.onlineexam.model.Admin;
import com.exam.onlineexam.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepo;

    public Admin AdminRegister(Admin admin) {
        return adminRepo.save(admin);
    }

    public Admin AdminLogin(String email, String password) {
        Admin admin = adminRepo.findByEmail(email);
        if (admin != null && admin.getPassword().equals(password)) {
            return admin;
        }
        return null;
    }

    public Admin findByEmail(String email) {
        return adminRepo.findByEmail(email);
    }

    public Admin getAdminById(Long id) {
        return adminRepo.findById(id).orElse(null);
    }

    public Admin updateAdmin(Admin admin) {
        return adminRepo.save(admin);
    }
}
