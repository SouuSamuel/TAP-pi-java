package br.com.conexaomusas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.NotificacaoResponse;
import br.com.conexaomusas.entity.Notificacao;
import br.com.conexaomusas.entity.Usuario;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.mapper.NotificacaoMapper;
import br.com.conexaomusas.repository.NotificacaoRepository;
import br.com.conexaomusas.repository.UsuarioRepository;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoMapper notificacaoMapper;

    public NotificacaoService(
        NotificacaoRepository notificacaoRepository,
        UsuarioRepository usuarioRepository,
        NotificacaoMapper notificacaoMapper
    ) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoMapper = notificacaoMapper;
    }

    @Transactional
    public void notificar(Usuario usuario, String mensagem) {
        notificacaoRepository.save(new Notificacao(usuario, mensagem));
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponse> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        return notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(usuarioId)
            .stream()
            .map(notificacaoMapper::toResponse)
            .toList();
    }

    @Transactional
    public NotificacaoResponse marcarComoLida(Long id) {
        Notificacao notificacao = notificacaoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação não encontrada"));
        notificacao.setLida(true);
        return notificacaoMapper.toResponse(notificacao);
    }
}
