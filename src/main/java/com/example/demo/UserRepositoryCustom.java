package com.example.demo;



public interface UserRepositoryCustom {
    // 名前が被っていなければ保存し、被っていたら何もしない（あるいはfalseを返す）
    boolean saveIfUnique(User user);
    boolean updateIfUnique(User user);
}