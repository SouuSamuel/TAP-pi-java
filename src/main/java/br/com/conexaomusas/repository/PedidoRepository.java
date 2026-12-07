package br.com.conexaomusas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteIdOrderByCriadoEmDesc(Long clienteId);

    boolean existsByClienteId(Long clienteId);
}
