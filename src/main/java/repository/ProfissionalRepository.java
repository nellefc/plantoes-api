package com.plantoes.plantoes_api.repository;

import com.plantoes.plantoes_api.model.Categoria;
import com.plantoes.plantoes_api.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    List<Profissional> findByCategoriaOrderByNomeAsc(Categoria categoria);
    List<Profissional> findAllByOrderByNomeAsc();
    boolean existsByRegistro(String registro);
}
