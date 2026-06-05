package com.aula.restAPI.controller;

import com.aula.restAPI.model.Chamado;
import com.aula.restAPI.model.User;
import com.aula.restAPI.repository.UserRepository;
import com.aula.restAPI.service.ChamadoService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/chamados")
public class ChamadoController {

    @Autowired
    private ChamadoService service;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
public String listar(@RequestParam(required = false) String status,
                     Model model,
                     HttpSession session) {

    User usuarioLogado =
            (User) session.getAttribute("usuarioLogado");

    if (usuarioLogado == null) {
        return "redirect:/";
    }

    boolean temFiltro =
            status != null && !status.isBlank();

    if ("ADMIN".equalsIgnoreCase(usuarioLogado.getTipoAcesso())) {

        if (temFiltro) {
            model.addAttribute("chamados",
                    service.listarPorStatus(status));
        } else {
            model.addAttribute("chamados",
                    service.listarTodos());
        }

    } else {

        if (temFiltro) {
            model.addAttribute("chamados",
                service.listarRelacionadosPorStatus(
                        usuarioLogado.getId(),
                        usuarioLogado.getSetor(),
                        status));
        } else {
            model.addAttribute("chamados",
                service.listarRelacionados(
                        usuarioLogado.getId(),
                        usuarioLogado.getSetor()));
        }
    }

    model.addAttribute("usuarioLogado", usuarioLogado);
    model.addAttribute("statusSelecionado", status);

    return "chamados";
}

    @GetMapping("/novo")
    public String novo(Model model, HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }

        Chamado chamado = new Chamado();

        chamado.setStatus("Aberto");
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setUsuario(usuarioLogado);

        model.addAttribute("chamado", chamado);
        model.addAttribute("usuarioLogado", usuarioLogado);

        return "formChamado";
    }
    @GetMapping("/atender/{id}")
    public String atender(@PathVariable Long id,
                          Model model,
                          HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }

        Chamado chamado = service.buscarPorId(id);

        if (chamado == null) {
            return "redirect:/chamados";
        }

        model.addAttribute("chamado", chamado);
        model.addAttribute("usuarioLogado", usuarioLogado);

        return "atenderChamado";
    }
    @PostMapping("/salvar-atendimento")
    public String salvarAtendimento(@ModelAttribute Chamado chamadoForm,
                                  HttpSession session) {

      User usuarioLogado =
              (User) session.getAttribute("usuarioLogado");

      if (usuarioLogado == null) {
          return "redirect:/";
      }

      Chamado chamadoBanco = service.buscarPorId(chamadoForm.getId());

      if (chamadoBanco == null) {
          return "redirect:/chamados";
      }

      if ("Concluído".equalsIgnoreCase(chamadoBanco.getStatus())) {
          return "redirect:/chamados";
      }

      chamadoBanco.setStatus("Concluído");
      chamadoBanco.setObservacaoAtendimento(
              chamadoForm.getObservacaoAtendimento());

      service.salvar(chamadoBanco);

      return "redirect:/chamados";
  }

    @PostMapping("/salvar")
    public String salvar(Chamado chamado, HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }

        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setUsuario(usuarioLogado);

        service.salvar(chamado);

        return "redirect:/chamados";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         Model model,
                         HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }

        Chamado chamado = service.buscarPorId(id);

        if (!"ADMIN".equalsIgnoreCase(usuarioLogado.getTipoAcesso())) {

            if (chamado.getUsuario() == null ||
                    !chamado.getUsuario().getId()
                            .equals(usuarioLogado.getId())) {

                return "redirect:/chamados";
            }
        }

        model.addAttribute("chamado", chamado);
        model.addAttribute("usuarioLogado", usuarioLogado);

        return "formChamado";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          HttpSession session) {

        User usuarioLogado =
                (User) session.getAttribute("usuarioLogado");

        if (usuarioLogado == null) {
            return "redirect:/";
        }

        Chamado chamado = service.buscarPorId(id);

        if ("ADMIN".equalsIgnoreCase(usuarioLogado.getTipoAcesso())) {
            service.excluir(id);
        } else {
            if (chamado.getUsuario() != null &&
                    chamado.getUsuario().getId()
                            .equals(usuarioLogado.getId())) {

                service.excluir(id);
            }
        }

        return "redirect:/chamados";
    }
}