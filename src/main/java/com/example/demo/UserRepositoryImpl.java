package com.example.demo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.transaction.annotation.Transactional; // インポートを忘れずに！

public class UserRepositoryImpl implements UserRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional // ★これを追加
    public boolean saveIfUnique(User user) {
        long count = (long) entityManager.createQuery("SELECT count(u) FROM User u WHERE u.name = :name")
                .setParameter("name", user.getName())
                .getSingleResult();

        if (count == 0) {
            entityManager.persist(user);
        }
        return false;
    }

    @Transactional // ★これを追加
    public boolean updateIfUnique(User user) {
        long count = (long) entityManager.createQuery("SELECT count(u) FROM User u WHERE u.name = :name")
                .setParameter("name", user.getName())
                .getSingleResult();

        if (count <= 1) {
            //entityManager.persist(user);
            // 修正後
            /*
            if (user.getId() == null) {
                entityManager.persist(user); // IDがなければ新規登録
            } else {
                entityManager.merge(user);   // IDがあれば更新（これが必要！）
            }

             */
            entityManager.merge(user);
            //return true;
        }
        return false;
    }

}