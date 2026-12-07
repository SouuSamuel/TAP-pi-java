package br.com.conexaomusas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.UsuarioRequest;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.entity.Usuario;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.mapper.UsuarioMapper;
import br.com.conexaomusas.repository.LojaRepository;
import br.com.conexaomusas.repository.NotificacaoRepository;
import br.com.conexaomusas.repository.PedidoRepository;
import br.com.conexaomusas.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final LojaRepository lojaRepository;
    private final PedidoRepository pedidoRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        LojaRepository lojaRepository,
        PedidoRepository pedidoRepository,
        NotificacaoRepository notificacaoRepository,
        UsuarioMapper usuarioMapper
    ) {
        this.usuarioRepository = usuarioRepository;
        this.lojaRepository = lojaRepository;
        this.pedidoRepository = pedidoRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        if (usuarioRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new RegraNegocioException("Já existe um usuário com este e-mail");
        }
        Usuario salvo = usuarioRepository.save(usuarioMapper.toEntity(request));
        return usuarioMapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(usuarioMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return usuarioMapper.toResponse(encontrar(id));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = encontrar(id);

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new RegraNegocioException("Já existe um usuário com este e-mail");
        }
        boolean deixaDeSerArtesa = usuario.getTipo() == TipoUsuario.ARTESA
            && request.tipo() != TipoUsuario.ARTESA;
        if (deixaDeSerArtesa && (usuario.getLoja() != null || lojaRepository.existsByAjudantesId(id))) {
            throw new RegraNegocioException("A artesã tem loja ou ajuda em uma loja; não pode mudar de tipo");
        }

        usuarioMapper.atualizarEntity(usuario, request);
        return usuarioMapper.toResponse(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = encontrar(id);

        if (usuario.getLoja() != null) {
            throw new RegraNegocioException("Usuária é dona de uma loja; exclua ou transfira a loja antes");
        }
        if (lojaRepository.existsByAjudantesId(id)) {
            throw new RegraNegocioException("Usuária é ajudante de uma loja; remova-a da loja antes");
        }
        if (pedidoRepository.existsByClienteId(id)) {
            throw new RegraNegocioException("Usuário possui pedidos e não pode ser excluído");
        }

        notificacaoRepository.deleteByUsuarioId(id);
        usuarioRepository.delete(usuario);
    }

    Usuario encontrar(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
