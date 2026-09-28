package com.empresa.arquiteturalimpa.application.jornada;

import com.empresa.arquiteturalimpa.domain.exception.EntityNotFoundException;
import com.empresa.arquiteturalimpa.domain.model.JornadaTrabalho;
import com.empresa.arquiteturalimpa.domain.repository.JornadaTrabalhoRepository;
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
    void deveBuscarJornadaPorId() {
        UUID id = UUID.randomUUID();
        JornadaTrabalho jornada = mock(JornadaTrabalho.class);

        when(jornadaRepository.findById(id))
                .thenReturn(Optional.of(jornada));

        JornadaTrabalho resultado = jornadaService.buscarPorId(id);

        assertNotNull(resultado);
        assertEquals(jornada, resultado);

        verify(jornadaRepository, times(1))
                .findById(id);
    }

    @Test
    void deveLancarExcecaoQuandoJornadaNaoForEncontrada() {
        UUID id = UUID.randomUUID();

        when(jornadaRepository.findById(id))
                .thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> jornadaService.buscarPorId(id)
        );

        assertEquals("Jornada não encontrada", exception.getMessage());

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

