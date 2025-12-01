package com.example.Projeto.api.financeira.Controller;

import com.example.Projeto.api.financeira.Entity.LoginDTO;
import com.example.Projeto.api.financeira.Entity.RegisterDTO;
import com.example.Projeto.api.financeira.Entity.User;
import com.example.Projeto.api.financeira.Repository.UserRepository;
import com.example.Projeto.api.financeira.Service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email já cadastrado.");
        }

        User user = new User();
        user.setNome(dto.getNome());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        userRepository.save(user);

        return ResponseEntity.ok("Usuário criado com sucesso!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {

        var user = userRepository.findByEmail(dto.getEmail());

        if (user.isEmpty()) {
            return ResponseEntity.status(401).body("Credenciais inválidas.");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.get().getPassword())) {
            return ResponseEntity.status(401).body("Credenciais inválidas.");
        }

        String token = jwtService.generateToken(dto.getEmail());

        return ResponseEntity.ok(token);
    }

}
