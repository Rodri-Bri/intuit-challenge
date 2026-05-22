package com.clinica.controller;

import com.clinica.model.Paciente;
import com.clinica.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/pacientes")
public class PacientesController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @GetMapping
    public List<Paciente> getAll() {
        return pacienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> getById(@PathVariable Integer id) {
        return pacienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Paciente> create(@RequestBody Paciente paciente) {
        paciente.setCreatedAt(LocalDateTime.now());
        paciente.setIsActive(true);
        paciente.setNoShowCount(0);
        paciente.setBloqueado(false);
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteRepository.save(paciente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Paciente paciente) {
        Paciente existing = pacienteRepository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();

        existing.setNombreCompleto(paciente.getNombreCompleto());
        existing.setDni(paciente.getDni());
        existing.setEmail(paciente.getEmail());
        existing.setTelefono(paciente.getTelefono());

        return ResponseEntity.ok(pacienteRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Paciente paciente = pacienteRepository.findById(id).orElse(null);
        if (paciente == null) return ResponseEntity.notFound().build();

        paciente.setIsActive(false);
        pacienteRepository.save(paciente);
        return ResponseEntity.noContent().build();
    }
}
