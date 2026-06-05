package com.aula.restAPI.controller;

import com.aula.restAPI.model.User;
import com.aula.restAPI.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@RequestParam String login,
                         @RequestParam String senha,
                         Model model,
                         HttpSession session) {

        User user = userRepository.findByLoginAndSenha(login, senha);

        if (user != null) {

            // Salva usuário na sessão
            session.setAttribute("usuarioLogado", user);

            // Vai para o Dashboard
            return "redirect:/dashboard";

        } else {

            model.addAttribute(
                    "erro",
                    "Login ou senha inválidos");

            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }
}