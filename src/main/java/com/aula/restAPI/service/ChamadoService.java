package com.aula.restAPI.service;

import com.aula.restAPI.model.Chamado;
import com.aula.restAPI.repository.ChamadoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChamadoService {

    @Autowired
    private ChamadoRepository repository;

    public List<Chamado> listarTodos() {
        return repository.findAll();
    }

    public List<Chamado> listarPorUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    public List<Chamado> listarPorStatus(String status) {
        return repository.findByStatus(status);
    }

    public List<Chamado> listarPorUsuarioEStatus(Long usuarioId,
                                                 String status) {
        return repository.findByUsuarioIdAndStatus(usuarioId, status);
    }
    public List<Chamado> listarPorSetorDestino(String setorDestino) {
    return repository.findBySetorDestino(setorDestino);
    }

    public List<Chamado> listarPorSetorDestinoEStatus(String setorDestino, String status) {
        return repository.findBySetorDestinoAndStatus(setorDestino, status);
    }
    public List<Chamado> listarRelacionados(Long usuarioId, String setor) {
    return listarTodos().stream()
            .filter(c ->
                    (c.getUsuario() != null &&
                     c.getUsuario().getId().equals(usuarioId))
                    ||
                    (c.getSetorOrigem() != null &&
                     c.getSetorOrigem().equalsIgnoreCase(setor))
                    ||
                    (c.getSetorDestino() != null &&
                     c.getSetorDestino().equalsIgnoreCase(setor))
            )
            .toList();
    }

    public List<Chamado> listarRelacionadosPorStatus(Long usuarioId,String setor,                                                     String status) {
        return listarRelacionados(usuarioId, setor).stream()
                .filter(c -> c.getStatus() != null &&
                             c.getStatus().equalsIgnoreCase(status))
                .toList();
    }
    public long totalRelacionados(Long usuarioId, String setor) {
        return listarRelacionados(usuarioId, setor).size();
    }

    public long totalRelacionadosPorStatus(Long usuarioId,String setor,String status) {    
        return listarRelacionadosPorStatus(usuarioId, setor, status).size();
    }

    public long totalChamados() {
        return repository.count();
    }

    public long totalAbertos() {
        return repository.countByStatus("Aberto");
    }

    public long totalEmAndamento() {
        return repository.countByStatus("Em andamento");
    }

    public long totalConcluidos() {
        return repository.countByStatus("Concluído");
    }

    public Chamado salvar(Chamado chamado) {
        return repository.save(chamado);
    }

    public Chamado buscar(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }

    public Chamado buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }
}