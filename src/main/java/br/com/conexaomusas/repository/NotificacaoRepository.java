package br.com.conexaomusas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.Notificacao;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByUsuarioIdOrderByCriadaEmDesc(Long usuarioId);

    void deleteByUsuarioId(Long usuarioId);
}
