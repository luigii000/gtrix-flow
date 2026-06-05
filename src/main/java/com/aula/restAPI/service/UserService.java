package com.aula.restAPI.service;

import com.aula.restAPI.model.User;
import com.aula.restAPI.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    public List<User> listarTodos() {

        return repository.findAll();
    }

    public User salvar(User user) {

        return repository.save(user);
    }

    public void deletar(Long id) {

        repository.deleteById(id);
    }

    public User buscarPorId(Long id) {

        return repository.findById(id).orElse(null);
    }
    public long totalUsuarios() {

        return repository.count();
    }   
    public long totalUsuariosPorSetor(String setor) {
    return repository.countBySetor(setor);
    }
}