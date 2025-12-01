package com.example.Projeto.api.financeira.Repository;

import com.example.Projeto.api.financeira.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
