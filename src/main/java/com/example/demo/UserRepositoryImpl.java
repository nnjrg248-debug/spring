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
/* entityManager は、一言で言うと「Javaのプログラムとデータベース（DB）を仲介する窓口」の役割
*createQuery(...)「DBに送る命令（クエリ）を組み立てる」
*setParameter("name", user.getName()) SQLの穴埋め」
* getSingleResult()　実際にDBへ問い合わせて、結果を1つ受け取る
* */

        if (count == 0) {
            entityManager.persist(user);
            return true;
        }
        return false;
    }

    @Transactional // ★これを追加
    public boolean updateIfUnique(User user) {
    // 自分（ID）以外の誰かが、この名前（name）をすでに使っていないか？
        long count = (long) entityManager.createQuery(
                        "SELECT count(u) FROM User u WHERE u.name = :name AND u.id <> :id")
                .setParameter("name", user.getName())
                .setParameter("id", user.getId())
                .getSingleResult();

        if (count ==0) {

            entityManager.merge(user);//「手元にあるUserデータの状態を、データベースに反映（同期）させる」処理
            return true;
        }
        return false;
    }

}