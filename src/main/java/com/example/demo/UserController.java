package com.example.demo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // TOPページ：一覧を表示
    @GetMapping("/")
    public String index4(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "index";
    }

    // 保存処理
    @PostMapping("/add")
    public String addUser(@RequestParam String name, @RequestParam Integer age, @RequestParam String job, RedirectAttributes redirectAttributes, Model model) {
        User user = new User();
        user.setName(name);
        user.setAge(age);
        user.setJob(job);

        Integer isSaved = userService.saveUser(user); // 戻り値を受け取るようにUserServiceも修正

        log.info("UserController：isSaved={}",isSaved);

        if (isSaved==1) {
            //redirectAttributes.addFlashAttribute("errorMessage", "エラー：その名前は既に登録されています");
            // エラー時：リダイレクトせず、今のデータをModelに入れてindexを表示
            model.addAttribute("errorMessage", "エラー：その名前は既に登録されています");

            // 入力中のデータを保持するために、再度リストを取得してindexを表示
            List<User> users = userService.findAllUsers();
            model.addAttribute("users", users);

            // ★ここが重要！入力値を再セット（index.htmlの各inputにth:value="${name}"などが必要）
            model.addAttribute("prevName", name);
            model.addAttribute("prevAge", age);
            model.addAttribute("prevJob", job);

            return "index"; // リダイレクトではなくテンプレート名を指定

        }else if(isSaved==2) {
            //redirectAttributes.addFlashAttribute("errorMessage", "エラー：その名前は既に登録されています");
            // エラー時：リダイレクトせず、今のデータをModelに入れてindexを表示
            model.addAttribute("errorMessage", "エラー：同一人物が既に登録されています");

            // 入力中のデータを保持するために、再度リストを取得してindexを表示
            List<User> users = userService.findAllUsers();
            model.addAttribute("users", users);

            // ★ここが重要！入力値を再セット（index.htmlの各inputにth:value="${name}"などが必要）
            model.addAttribute("prevName", name);
            model.addAttribute("prevAge", age);
            model.addAttribute("prevJob", job);

            return "index"; // リダイレクトではなくテンプレート名を指定

        }
        // else {
        log.info("UserController：isSaved=2");

        //    redirectAttributes.addFlashAttribute("message", "保存に成功しました！");
     //   }

        return "redirect:/";
    }

    // データを更新する
    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user, RedirectAttributes redirectAttributes, Model model) { // Modelに変更
        //boolean isSaved = userService.saveUser(user);
        boolean isSaved = userService.updateUser(user);
        if (!isSaved) {
            // 直接 "edit" を返す場合は、Modelにメッセージを入れる
            model.addAttribute("errorMessage", "エラー：その名前は既に登録されています");
            // userオブジェクトはすでに入力値が入っているので、そのままeditに渡される



            return "edit";
        } else {
            // 成功時は一覧に飛ばすので RedirectAttributes を使う
            // (引数に RedirectAttributes redirectAttributes を残しておいてOKです)
         //   redirectAttributes.addFlashAttribute("message", "更新に成功しました！");
            return "redirect:/";
        }
    }

    // 削除処理
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/";
    }

    // 編集画面を表示する
    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userService.findUser(id);
        model.addAttribute("user", user);
        return "edit";
    }


}