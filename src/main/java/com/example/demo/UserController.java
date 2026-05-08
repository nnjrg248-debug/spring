package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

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
    public String addUser1(@RequestParam String name, @RequestParam Integer age, @RequestParam String job, RedirectAttributes redirectAttributes) {
        User user = new User();
        user.setName(name);
        user.setAge(age);
        user.setJob(job);

        boolean isSaved = userService.saveUser(user); // 戻り値を受け取るようにUserServiceも修正
        if (!isSaved) {
            // 画面に渡すエラーメッセージをセット
            //redirectAttributes.addFlashAttribute("errorMessage", "その名前は既に登録されています");
            redirectAttributes.addFlashAttribute("errorMessage", "エラー：その名前は既に登録されています");
        } else {


            redirectAttributes.addFlashAttribute("message", "保存に成功しました！");
        }

        return "redirect:/";
    }

    // データを更新する
    @PostMapping("/update")
    public String updateUser2(@ModelAttribute User user, RedirectAttributes redirectAttributes, Model model) { // Modelに変更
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
            redirectAttributes.addFlashAttribute("message", "更新に成功しました！");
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