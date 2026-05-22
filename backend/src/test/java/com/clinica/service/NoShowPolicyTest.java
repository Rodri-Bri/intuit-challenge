package com.clinica.service;

import com.clinica.model.Paciente;
import com.clinica.model.Turno;
import com.clinica.repository.PacienteRepository;
import com.clinica.repository.TurnoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoShowPolicyTest {

    @Mock private PacienteRepository pacienteRepository;
    @Mock private TurnoRepository turnoRepository;
    @InjectMocks private NoShowService noShowService;

    @Test
    void registrarNoShow_incrementaContadorDelPaciente() {
        Paciente paciente = buildPaciente(1, 0, false, null);
        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(turnoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        noShowService.registrarNoShow(buildTurno(1, 1));

        assertThat(paciente.getNoShowCount()).isEqualTo(1);
        assertThat(paciente.getBloqueado()).isFalse();
    }

    @Test
    void registrarNoShow_bloqueaPacienteAlLlegarAlUmbral() {
        Paciente paciente = buildPaciente(1, NoShowService.NOSHOW_BLOCK_THRESHOLD - 1, false, null);
        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(turnoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        noShowService.registrarNoShow(buildTurno(1, 1));

        assertThat(paciente.getNoShowCount()).isEqualTo(NoShowService.NOSHOW_BLOCK_THRESHOLD);
        assertThat(paciente.getBloqueado()).isTrue();
        assertThat(paciente.getFechaBloqueo()).isNotNull();
    }

    @Test
    void isBlocked_desbloquea_automaticamente_tras_periodo_de_bloqueo() {
        LocalDateTime fechaBloqueoVencida = LocalDateTime.now().minusDays(NoShowService.BLOCK_DURATION_DAYS + 1);
        Paciente paciente = buildPaciente(1, NoShowService.NOSHOW_BLOCK_THRESHOLD, true, fechaBloqueoVencida);

        boolean resultado = noShowService.isBlocked(paciente);

        assertThat(resultado).isFalse();
        assertThat(paciente.getBloqueado()).isFalse();
        assertThat(paciente.getNoShowCount()).isEqualTo(0);
    }

    private Paciente buildPaciente(int id, int noShowCount, boolean bloqueado, LocalDateTime fechaBloqueo) {
        Paciente p = new Paciente();
        p.setId(id);
        p.setNoShowCount(noShowCount);
        p.setBloqueado(bloqueado);
        p.setFechaBloqueo(fechaBloqueo);
        return p;
    }

    private Turno buildTurno(int id, int pacienteId) {
        Turno t = new Turno();
        t.setId(id);
        t.setPacienteId(pacienteId);
        return t;
    }
}
