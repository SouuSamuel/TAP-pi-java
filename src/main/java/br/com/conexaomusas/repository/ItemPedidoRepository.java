package br.com.conexaomusas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.ItemPedido;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    /** Itens que uma loja precisa atender (consulta pela FK loja_id). */
    List<ItemPedido> findByLojaIdOrderByIdDesc(Long lojaId);

    boolean existsByProdutoId(Long produtoId);

    boolean existsByLojaId(Long lojaId);
}
