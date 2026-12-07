package br.com.conexaomusas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.Loja;

public interface LojaRepository extends JpaRepository<Loja, Long> {

    boolean existsByDonaId(Long donaId);

    boolean existsByDonaIdAndIdNot(Long donaId, Long id);

    boolean existsByAjudantesId(Long usuarioId);
}
