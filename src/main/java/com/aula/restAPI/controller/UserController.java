package com.aula.restAPI.controller;

import com.aula.restAPI.model.User;
import com.aula.restAPI.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/usuarios")
public class UserController {

    @Autowired
    private UserService service;

    @GetMapping
    public String listar(Model model, HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null ||
                !usuarioLogado.getTipoAcesso().equalsIgnoreCase("ADMIN")) {

            return "redirect:/chamados";
        }

        model.addAttribute("usuarios", service.listarTodos());

        return "home";
    }

    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("usuario", new User());

        return "form";
    }

    @PostMapping("/salvar")
    public String salvar(User user) {

        service.salvar(user);

        return "redirect:/chamados/novo";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        model.addAttribute("usuario", service.buscarPorId(id));

        return "edit";
    }

    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable Long id,
                          HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        // Somente ADMIN pode excluir usuários
        if (usuarioLogado == null ||
                !"ADMIN".equalsIgnoreCase(usuarioLogado.getTipoAcesso())) {

            return "redirect:/chamados";
        }

        User usuarioParaExcluir =
                service.buscarPorId(id);

        // Não deixar excluir o último ADMIN
        if (usuarioParaExcluir != null &&
                "ADMIN".equalsIgnoreCase(usuarioParaExcluir.getTipoAcesso())) {

            long totalAdmins = service.listarTodos()
                    .stream()
                    .filter(u -> "ADMIN".equalsIgnoreCase(u.getTipoAcesso()))
                    .count();

            if (totalAdmins <= 1) {

                System.out.println(
                        "Não é possível excluir o último administrador.");

                return "redirect:/usuarios";
            }
        }

        service.deletar(id);

        return "redirect:/usuarios";
    }
}