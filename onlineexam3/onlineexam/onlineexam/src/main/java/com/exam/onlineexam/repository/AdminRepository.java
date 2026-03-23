package com.exam.onlineexam.repository;

import com.exam.onlineexam.model.Admin;
import com.exam.onlineexam.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Admin findByEmail(String email);
}
