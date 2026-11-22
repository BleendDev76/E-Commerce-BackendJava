package cl.backend.javaSpring.categoria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.backend.javaSpring.categoria.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

}
