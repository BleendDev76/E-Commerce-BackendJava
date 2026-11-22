package cl.backend.javaSpring.boleta.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.backend.javaSpring.boleta.model.Boleta;

public interface BoletaRepository extends JpaRepository<Boleta, UUID> {

    List<Boleta> findByUsuarioIdOrderByFechaEmisionDesc(UUID usuarioId);

}