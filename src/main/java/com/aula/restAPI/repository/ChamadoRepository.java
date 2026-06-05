package com.aula.restAPI.repository;

import com.aula.restAPI.model.Chamado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository
        extends JpaRepository<Chamado, Long> {

    List<Chamado> findByUsuarioId(Long usuarioId);

    List<Chamado> findByStatus(String status);

    List<Chamado> findByUsuarioIdAndStatus(Long usuarioId, String status);
    
    List<Chamado> findBySetorDestino(String setorDestino);

    List<Chamado> findBySetorDestinoAndStatus(String setorDestino, String status);

    long countByStatus(String status);
}