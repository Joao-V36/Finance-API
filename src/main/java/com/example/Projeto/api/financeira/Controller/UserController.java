package com.example.Projeto.api.financeira.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @GetMapping("/me")
    public String me() {
        return "Você está autenticado como USER ou ADMIN.";
    }
}
