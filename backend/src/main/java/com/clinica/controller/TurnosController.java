package com.clinica.controller;

import com.clinica.helpers.DateTimeUtils;
import com.clinica.model.*;
import com.clinica.repository.*;
import com.clinica.service.NoShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/turnos")
public class TurnosController {

    @Autowired private TurnoRepository turnoRepository;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private MedicoRepository medicoRepository;
    @Autowired private NoShowService noShowService;

    @GetMapping
    public List<Turno> getAll() {
        return turnoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return turnoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crearTurno(@RequestBody TurnoRequest req) {
        Paciente paciente = pacienteRepository.findById(req.pacienteId).orElse(null);
        if (paciente == null)
            return ResponseEntity.status(404).body(Map.of("mensaje", "Paciente no encontrado."));

        if (noShowService.isBlocked(paciente))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El paciente se encuentra bloqueado para agendar turnos online."));

        if (!medicoRepository.existsById(req.medicoId))
            return ResponseEntity.status(404).body(Map.of("mensaje", "Médico no encontrado."));

        boolean conflicto = turnoRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(
                req.medicoId, req.fechaHora, EstadoTurno.Cancelado);
        if (conflicto)
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El médico ya tiene un turno en ese horario."));

        Turno turno = new Turno();
        turno.setPacienteId(paciente.getId());
        turno.setMedicoId(req.medicoId);
        turno.setFechaHora(req.fechaHora);
        turno.setMotivo(req.motivo);
        turno.setFechaCreacion(LocalDateTime.now());
        turno.setEstado(EstadoTurno.Pendiente);

        return ResponseEntity.status(201).body(turnoRepository.save(turno));
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarTurno(@PathVariable Integer id) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        if (turno.getEstado() == EstadoTurno.Cancelado || turno.getEstado() == EstadoTurno.NoShow)
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El turno ya fue cancelado o marcado como ausencia."));

        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), turno.getFechaHora());

        if (horasRestantes < 24) {
            return ResponseEntity.ok(noShowService.registrarNoShow(turno));
        }

        turno.setEstado(EstadoTurno.Cancelado);
        return ResponseEntity.ok(turnoRepository.save(turno));
    }

    @PostMapping("/{id}/ausencia")
    public ResponseEntity<?> marcarAusencia(@PathVariable Integer id) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        if (!DateTimeUtils.isWithinCancellationWindow(turno.getFechaHora()))
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La ausencia solo puede registrarse dentro de las 24 horas posteriores al turno."));

        return ResponseEntity.ok(noShowService.registrarNoShow(turno));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id, @RequestBody ActualizarEstadoRequest req) {
        Turno turno = turnoRepository.findById(id).orElse(null);
        if (turno == null) return ResponseEntity.notFound().build();

        turno.setEstado(req.estado);
        return ResponseEntity.ok(turnoRepository.save(turno));
    }

    static class TurnoRequest {
        public Integer pacienteId;
        public Integer medicoId;
        public LocalDateTime fechaHora;
        public String motivo;
    }

    static class ActualizarEstadoRequest {
        public EstadoTurno estado;
    }
}
