package com.example.Projeto.api.financeira.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/info")
    public String info() {
        return "Acesso permitido! Você é ADMIN.";
    }
}
