package com.biblioteca.service.impl;

import com.biblioteca.dto.EjemplarRequest;
import com.biblioteca.dto.EjemplarResponse;
import com.biblioteca.model.Ejemplar;
import com.biblioteca.repository.EjemplarRepository;
import com.biblioteca.service.EjemplarService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EjemplarServiceImpl implements EjemplarService {

    private final EjemplarRepository ejemplarRepository;

    // Spring Boot inyecta automáticamente el repositorio aquí mediante el constructor
    public EjemplarServiceImpl(EjemplarRepository ejemplarRepository) {
        this.ejemplarRepository = ejemplarRepository;
    }


    // Crear un nuevo ejemplar

    @Override
    public EjemplarResponse crearEjemplar(EjemplarRequest request) {
        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setCodigoEjemplar(request.getCodigoEjemplar());
        ejemplar.setEstado(request.getEstado());
        ejemplar.setUbicacion(request.getUbicacion());
        ejemplar.setLibroId(request.getLibroId());

        Ejemplar ejemplarGuardado = ejemplarRepository.save(ejemplar);

        EjemplarResponse response = mapToResponse(ejemplarGuardado);
        return response;
    }

    // Actualizar un ejemplar existente

    @Override
    public EjemplarResponse actualizarEjemplar(String id, EjemplarRequest request) {
        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con id: " + id));

        ejemplar.setCodigoEjemplar(request.getCodigoEjemplar());
        ejemplar.setEstado(request.getEstado());
        ejemplar.setUbicacion(request.getUbicacion());
        ejemplar.setLibroId(request.getLibroId());

        Ejemplar ejemplarActualizado = ejemplarRepository.save(ejemplar);

        EjemplarResponse response = mapToResponse(ejemplarActualizado);
        return response;
    }


    // Eliminar un ejemplar

    @Override
    public void eliminarEjemplar(String id) {
        if (!ejemplarRepository.existsById(id)) {
            throw new RuntimeException("Ejemplar no encontrado con id: " + id);
        }

        ejemplarRepository.deleteById(id);
    }

    // Consultar un ejemplar por su ID

    @Override
    public EjemplarResponse consultarEjemplar(String id) {
        Ejemplar ejemplar = ejemplarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado con id: " + id));

        EjemplarResponse response = mapToResponse(ejemplar);
        return response;
    }

    // Listar todos los ejemplares registrados

    @Override
    public List<EjemplarResponse> listarEjemplares() {
        List<EjemplarResponse> listaEjemplares = ejemplarRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return listaEjemplares;
    }

    // ─────────────────────────────────────────────
    // Método auxiliar: convierte Ejemplar → EjemplarResponse
    // ─────────────────────────────────────────────
    private EjemplarResponse mapToResponse(Ejemplar ejemplar) {
        return new EjemplarResponse(
                ejemplar.getId(),
                ejemplar.getCodigoEjemplar(),
                ejemplar.getEstado(),
                ejemplar.getUbicacion(),
                ejemplar.getLibroId()
        );
    }
}