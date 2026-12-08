package com.empresa.mvcpontoeletronico.services;

import com.empresa.mvcpontoeletronico.entities.JornadaTrabalho;
import com.empresa.mvcpontoeletronico.repositories.JornadaTrabalhoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service para consulta de jornadas de trabalho
 * Arquitetura MVC: Camada de Negócio (Service)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class JornadaTrabalhoService {

    private final JornadaTrabalhoRepository jornadaRepository;

    public List<JornadaTrabalho> listarJornadas() {
        return jornadaRepository.findAllByOrderByHorasSemanaisAsc();
    }

    public Optional<JornadaTrabalho> buscarPorId(UUID id) {
        return jornadaRepository.findById(id);
    }

    public List<JornadaTrabalho> buscarPorNome(String nome) {
        return jornadaRepository.findByNomeContainingIgnoreCase(nome);
    }
}
