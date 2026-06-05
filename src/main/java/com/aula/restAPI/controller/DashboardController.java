package com.aula.restAPI.controller;

import com.aula.restAPI.model.User;
import com.aula.restAPI.service.ChamadoService;
import com.aula.restAPI.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private ChamadoService chamadoService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }
        if ("ADMIN".equalsIgnoreCase(usuarioLogado.getTipoAcesso())) {
     
        model.addAttribute("totalChamados", chamadoService.totalChamados());
        model.addAttribute("totalAbertos", chamadoService.totalAbertos());
        model.addAttribute("totalEmAndamento", chamadoService.totalEmAndamento());
        model.addAttribute("totalConcluidos", chamadoService.totalConcluidos());
        model.addAttribute("totalUsuarios", userService.totalUsuarios()); 
        model.addAttribute("totalUsuariosSetor", userService.totalUsuariosPorSetor(usuarioLogado.getSetor())
        );
   

        } else {

            model.addAttribute("totalChamados",
                    chamadoService.totalRelacionados(
                            usuarioLogado.getId(),
                            usuarioLogado.getSetor()));

            model.addAttribute("totalAbertos",
                    chamadoService.totalRelacionadosPorStatus(
                            usuarioLogado.getId(),
                            usuarioLogado.getSetor(),
                            "Aberto"));

            model.addAttribute("totalEmAndamento",
                    chamadoService.totalRelacionadosPorStatus(
                            usuarioLogado.getId(),
                            usuarioLogado.getSetor(),
                            "Em andamento"));

            model.addAttribute("totalConcluidos",
                    chamadoService.totalRelacionadosPorStatus(
                            usuarioLogado.getId(),
                            usuarioLogado.getSetor(),
                            "Concluído"));
            }
                       
            model.addAttribute("usuarioLogado", usuarioLogado);

            return "dashboard";
        }
}