package com.example.demo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.*;

@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "名前を入力してください")
    private String name;

    @NotNull(message = "年齢を入力してください")
    @Min(value = 0, message = "年齢は0歳以上にしてください")
    @Max(value = 100, message = "年齢は100歳以下にしてください")
    private Integer age;

    @NotBlank(message = "職業を入力してください")
    private String job;



    @Column(unique = true) // ★これを追加すると、DB側で名前の重複を物理的に防げます
    //private String name;

    // --- Getter / Setter (これらがないとThymeleafで表示できません) ---

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }
    public void setAge(Integer age) {
        this.age = age;
    }

    public String getJob() {
        return job;
    }
    public void setJob(String job) {
        this.job = job;
    }
}