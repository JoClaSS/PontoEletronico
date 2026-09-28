package com.empresa.mvcpontoeletronico.services;

import com.empresa.mvcpontoeletronico.entities.JornadaTrabalho;
import com.empresa.mvcpontoeletronico.repositories.JornadaTrabalhoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JornadaTrabalhoServiceTest {

    @Mock
    private JornadaTrabalhoRepository jornadaRepository;

    @InjectMocks
    private JornadaTrabalhoService jornadaService;

    @Test
    void deveListarJornadas() {
        List<JornadaTrabalho> jornadas = List.of(
                mock(JornadaTrabalho.class),
                mock(JornadaTrabalho.class)
        );

        when(jornadaRepository.findAllByOrderByHorasSemanaisAsc())
                .thenReturn(jornadas);

        List<JornadaTrabalho> resultado = jornadaService.listarJornadas();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(jornadas, resultado);

        verify(jornadaRepository, times(1))
                .findAllByOrderByHorasSemanaisAsc();
    }

    @Test
    void deveBuscarJornadaPorIdQuandoEncontrada() {
        UUID id = UUID.randomUUID();
        JornadaTrabalho jornada = mock(JornadaTrabalho.class);

        when(jornadaRepository.findById(id))
                .thenReturn(Optional.of(jornada));

        Optional<JornadaTrabalho> resultado =
                jornadaService.buscarPorId(id);

        assertTrue(resultado.isPresent());
        assertEquals(jornada, resultado.get());

        verify(jornadaRepository, times(1))
                .findById(id);
    }

    @Test
    void deveRetornarOptionalVazioQuandoJornadaNaoForEncontrada() {
        UUID id = UUID.randomUUID();

        when(jornadaRepository.findById(id))
                .thenReturn(Optional.empty());

        Optional<JornadaTrabalho> resultado =
                jornadaService.buscarPorId(id);

        assertTrue(resultado.isEmpty());

        verify(jornadaRepository, times(1))
                .findById(id);
    }

    @Test
    void deveBuscarJornadasPorNome() {
        String nome = "Administrativo";

        List<JornadaTrabalho> jornadas = List.of(
                mock(JornadaTrabalho.class)
        );

        when(jornadaRepository.findByNomeContainingIgnoreCase(nome))
                .thenReturn(jornadas);

        List<JornadaTrabalho> resultado =
                jornadaService.buscarPorNome(nome);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(jornadas, resultado);

        verify(jornadaRepository, times(1))
                .findByNomeContainingIgnoreCase(nome);
    }
}

