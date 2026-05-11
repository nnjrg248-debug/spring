package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long>,UserRepositoryCustom {
    // これだけでsave()やfindAll()が使えるようになります
}
