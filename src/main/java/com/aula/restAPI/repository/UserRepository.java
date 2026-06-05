package com.aula.restAPI.repository;

import com.aula.restAPI.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByLoginAndSenha(String login, String senha);
    long countBySetor(String setor);

}