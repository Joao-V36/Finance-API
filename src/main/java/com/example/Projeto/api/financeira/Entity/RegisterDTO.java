package com.example.Projeto.api.financeira.Entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

@Getter @Setter
public class RegisterDTO {

    private String nome;
    private String email;
    private String password;
}
