package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

// ★「, UserRepositoryCustom」を書き足してください
public interface UserRepository extends JpaRepository<User, Long>, UserRepositoryCustom {
    // これで、JpaRepositoryの標準機能 ＋ UserRepositoryCustomの独自機能 が合体します
}