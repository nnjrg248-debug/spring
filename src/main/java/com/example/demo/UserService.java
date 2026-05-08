package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.logging.Logger;

@Service
public class UserService {

    private static final Logger log = Logger.getLogger(UserService.class.getName());

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }


    public Integer saveUser(User user) { // void から boolean に変更
        Integer isSaved = repository.saveIfUnique(user);

        if (isSaved==0) {
            log.info("新規登録成功: " + user.getName());
        } else {
            log.warning("重複エラー: " + user.getName() + " は既に存在します");
        }
        log.info("UserService：isSaved= " + isSaved);

        return isSaved; // ★ 結果（成功したか失敗したか）を呼び出し元に返す
    }



    public boolean updateUser(User user) {
        //repository.save(user);
        boolean isSaved = repository.updateIfUnique(user);

        if (isSaved) {
            log.info("新規登録成功: " + user.getName());
        } else {
            log.warning("重複エラー: " + user.getName() + " は既に存在します");
        }
        return isSaved; // ★ 結果（成功したか失敗したか）を呼び出し元に返す
    }





    public List<User> findAllUsers() {
        return repository.findAll();
    }



    public void deleteUser(Long id) {
        repository.deleteById(id);
    }

    public User findUser(Long id) {
        return repository.findById(id).orElseThrow();
    }





}