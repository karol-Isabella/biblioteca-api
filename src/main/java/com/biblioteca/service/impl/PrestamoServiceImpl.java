package com.biblioteca.service.impl;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.model.Ejemplar;
import com.biblioteca.model.Prestamo;
import com.biblioteca.repository.EjemplarRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.UsuarioRepository;
import com.biblioteca.service.PrestamoService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final EjemplarRepository ejemplarRepository;
    private final UsuarioRepository usuarioRepository;

    public PrestamoServiceImpl(PrestamoRepository prestamoRepository,
                               EjemplarRepository ejemplarRepository,
                               UsuarioRepository usuarioRepository) {
        this.prestamoRepository = prestamoRepository;
        this.ejemplarRepository = ejemplarRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Crear un nuevo préstamo de libro
    @Override
    public PrestamoResponse crearPrestamo(PrestamoRequest request) {

        usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + request.getUsuarioId()));


        Ejemplar ejemplar = ejemplarRepository.findById(request.getEjemplarId())
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con id: " + request.getEjemplarId()));

        //  Validar que el ejemplar se encuentre disponible
        if (!"DISPONIBLE".equals(ejemplar.getEstado())) {
            throw new RuntimeException("El ejemplar no está disponible. Estado actual: " + ejemplar.getEstado());
        }

        // Cambiar el estado del ejemplar a PRESTADO y guardar el cambio
        ejemplar.setEstado("PRESTADO");
        ejemplarRepository.save(ejemplar);

        // Instanciar y setear los datos del nuevo Préstamo
        Prestamo prestamo = new Prestamo();
        prestamo.setUsuarioId(request.getUsuarioId());
        prestamo.setEjemplarId(request.getEjemplarId());
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaDevolucionEsperada(LocalDate.now().plusDays(14));
        prestamo.setFechaDevolucionReal(null);
        prestamo.setEstado("ACTIVO");

        // Guardar el préstamo en MongoDB
        Prestamo prestamoGuardado = prestamoRepository.save(prestamo);

        // Mapear y retornar la respuesta
        PrestamoResponse response = mapToResponse(prestamoGuardado);
        return response;
    }

    // Registrar la devolución de un ejemplar

    @Override
    public PrestamoResponse registrarDevolucion(String id) {
        // Buscar el préstamo existente. Si no existe, lanzar excepción
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado con id: " + id));

        // Validar que no se haya devuelto previamente
        if ("DEVUELTO".equals(prestamo.getEstado())) {
            throw new RuntimeException("Este préstamo ya fue devuelto.");
        }

        // Buscar el ejemplar asociado y volver a cambiar su estado a DISPONIBLE
        Ejemplar ejemplar = ejemplarRepository.findById(prestamo.getEjemplarId())
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con id: " + prestamo.getEjemplarId()));
        ejemplar.setEstado("DISPONIBLE");
        ejemplarRepository.save(ejemplar);

        // Actualizar los datos de cierre del préstamo
        prestamo.setEstado("DEVUELTO");
        prestamo.setFechaDevolucionReal(LocalDate.now());

        // Guardar los cambios del préstamo en la base de datos
        Prestamo prestamoActualizado = prestamoRepository.save(prestamo);

        // Mapear y retornar la respuesta
        PrestamoResponse response = mapToResponse(prestamoActualizado);
        return response;
    }


    // Consultar un préstamo por su ID

    @Override
    public PrestamoResponse consultarPrestamo(String id) {
        // Buscar el préstamo en MongoDB
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado con id: " + id));

        // Convertir a DTO de respuesta y retornar
        PrestamoResponse response = mapToResponse(prestamo);
        return response;
    }


    // Listar todos los préstamos registrados

    @Override
    public List<PrestamoResponse> listarPrestamos() {
        // Obtener la lista completa de préstamos y transformarla usando Streams
        List<PrestamoResponse> listaDevolución = prestamoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return listaDevolución;
    }

    // ─────────────────────────────────────────────
    // Método auxiliar: convierte Prestamo → PrestamoResponse
    // ─────────────────────────────────────────────
    private PrestamoResponse mapToResponse(Prestamo prestamo) {
        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getUsuarioId(),
                prestamo.getEjemplarId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucionEsperada(),
                prestamo.getFechaDevolucionReal(),
                prestamo.getEstado()
        );
    }
}