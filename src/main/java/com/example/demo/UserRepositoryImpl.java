package com.example.demo;
import java.util.List;
import java.util.logging.Logger;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.transaction.annotation.Transactional; // インポートを忘れずに！

public class UserRepositoryImpl implements UserRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;
    private static final Logger log = Logger.getLogger(UserService.class.getName());

    @Override
    @Transactional // ★これを追加
    public Integer saveIfUnique(User user) {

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
            return 0;
        }

        // "SELECT count(u) FROM User u WHERE u.name = :name AND u.age = :age AND u.job = :job ")
        //   "SELECT count(u) FROM User u WHERE u.name = :name AND u.age = :age AND u.job = :job AND u.id <> :id")
        long count0 = (long) entityManager.createQuery(
                        "SELECT count(u) FROM User u WHERE u.name = :name AND u.age = :age AND u.job = :job ")

                .setParameter("name", user.getName())
                .setParameter("age", user.getAge())
                .setParameter("job", user.getJob())
                //  .setParameter("id", user.getId())   条件に「AND u.id <> :id　」を入れなる必要がない理由は
                //新規登録時のIDはNULLとなり、条件式にNULL比較が入ると「不明（Unknown）」 となり、結果が true にも false にもならず不成立となる
                .getSingleResult();
        if (count0 ==1) {


            log.info("UserRepositoryImpl：return 2; ");
            return 2;
        }

        log.info("UserRepositoryImpl：return 1 ");
        return 1;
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