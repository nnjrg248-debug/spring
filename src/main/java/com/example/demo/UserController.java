package com.example.demo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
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
    public String addUser(
            @Validated @ModelAttribute User user, // ★1: まとめて受け取り、バリデーションを実行
            BindingResult result,                 // ★2: エラー結果を受け取る箱（直後に置く）
            RedirectAttributes redirectAttributes,
            Model model)
    {

        // 1. バリデーションエラーがあるか確認
        if (result.hasErrors()) {
            // ★ 最初に見つかったエラーメッセージを取得してセットする例
            String errorMsg = result.getAllErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", errorMsg);

            return prepareErrorView(model, user); // 前に作った共通メソッドで画面を戻す
        }

        // --- B: DB保存時の重複チェックなどの処理 ---
        Integer isSaved = userService.saveUser(user);
        log.info("UserController：isSaved={}", isSaved);

        if (isSaved == 1) {
            model.addAttribute("errorMessage", "エラー：その名前は既に登録されています");
            return prepareErrorView(model, user);
        } else if (isSaved == 2) {
            model.addAttribute("errorMessage", "エラー：同一人物が既に登録されています");
            return prepareErrorView(model, user);
        }

        // 成功時
        //redirectAttributes.addFlashAttribute("message", "保存に成功しました！");
        return "redirect:/";
    }

    /** エラー時に表示用のデータをセットする共通メソッド（重複コードを整理） */
    private String prepareErrorView(Model model, User user) {
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("prevName", user.getName());
        model.addAttribute("prevAge", user.getAge());
        model.addAttribute("prevJob", user.getJob());
        return "index";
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