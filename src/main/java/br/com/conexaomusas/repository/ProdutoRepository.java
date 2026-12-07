package br.com.conexaomusas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByLojaId(Long lojaId);

    boolean existsByLojaId(Long lojaId);
}
