package com.clinica.service;

import com.clinica.model.EstadoTurno;
import com.clinica.model.Paciente;
import com.clinica.model.Turno;
import com.clinica.repository.PacienteRepository;
import com.clinica.repository.TurnoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class NoShowService {

    private final PacienteRepository pacienteRepository;
    private final TurnoRepository turnoRepository;

    public NoShowService(PacienteRepository pacienteRepository, TurnoRepository turnoRepository) {
        this.pacienteRepository = pacienteRepository;
        this.turnoRepository = turnoRepository;
    }

    @Transactional
    public Turno registrarNoShow(Turno turno) {
        turno.setEstado(EstadoTurno.NoShow);
        turnoRepository.save(turno);

        Paciente paciente = pacienteRepository.findById(turno.getPacienteId()).orElseThrow();
        int count = (paciente.getNoShowCount() == null ? 0 : paciente.getNoShowCount()) + 1;
        paciente.setNoShowCount(count);

        if (count >= 3 && !Boolean.TRUE.equals(paciente.getBloqueado())) {
            paciente.setBloqueado(true);
            paciente.setFechaBloqueo(LocalDateTime.now());
        }

        pacienteRepository.save(paciente);
        return turno;
    }

    public boolean isBlocked(Paciente paciente) {
        if (!Boolean.TRUE.equals(paciente.getBloqueado())) return false;

        if (paciente.getFechaBloqueo() != null &&
                paciente.getFechaBloqueo().plusDays(30).isBefore(LocalDateTime.now())) {
            paciente.setBloqueado(false);
            paciente.setNoShowCount(0);
            paciente.setFechaBloqueo(null);
            pacienteRepository.save(paciente);
            return false;
        }

        return true;
    }
}
