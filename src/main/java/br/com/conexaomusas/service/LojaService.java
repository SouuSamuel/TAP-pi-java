package br.com.conexaomusas.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.UsuarioResumo;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.entity.Usuario;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.mapper.LojaMapper;
import br.com.conexaomusas.mapper.UsuarioMapper;
import br.com.conexaomusas.repository.ItemPedidoRepository;
import br.com.conexaomusas.repository.LojaRepository;
import br.com.conexaomusas.repository.ProdutoRepository;
import br.com.conexaomusas.repository.UsuarioRepository;

@Service
public class LojaService {

    private final LojaRepository lojaRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LojaMapper lojaMapper;
    private final UsuarioMapper usuarioMapper;

    public LojaService(
        LojaRepository lojaRepository,
        ProdutoRepository produtoRepository,
        ItemPedidoRepository itemPedidoRepository,
        UsuarioRepository usuarioRepository,
        LojaMapper lojaMapper,
        UsuarioMapper usuarioMapper
    ) {
        this.lojaRepository = lojaRepository;
        this.produtoRepository = produtoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.lojaMapper = lojaMapper;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional
    public LojaResponse cadastrar(LojaRequest request) {
        Usuario dona = encontrarArtesa(request.donaId());

        // Regra 1:1: cada artesã tem no máximo uma loja
        if (lojaRepository.existsByDonaId(dona.getId())) {
            throw new RegraNegocioException("Esta artesã já possui uma loja");
        }

        Loja salva = lojaRepository.save(lojaMapper.toEntity(request, dona));
        return lojaMapper.toResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<LojaResponse> listar() {
        return lojaRepository.findAll().stream().map(lojaMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LojaResponse buscarPorId(Long id) {
        return lojaMapper.toResponse(encontrarLoja(id));
    }

    @Transactional
    public LojaResponse atualizar(Long id, LojaRequest request) {
        Loja loja = encontrarLoja(id);
        Usuario dona = encontrarArtesa(request.donaId());

        if (lojaRepository.existsByDonaIdAndIdNot(dona.getId(), id)) {
            throw new RegraNegocioException("Esta artesã já possui outra loja");
        }
        // Se a nova dona era ajudante, deixa de ser
        loja.getAjudantes().removeIf(a -> a.getId().equals(dona.getId()));

        lojaMapper.atualizarEntity(loja, request, dona);
        return lojaMapper.toResponse(loja);
    }

    @Transactional
    public void excluir(Long id) {
        Loja loja = encontrarLoja(id);

        if (produtoRepository.existsByLojaId(id)) {
            throw new RegraNegocioException("Não é possível excluir uma loja com produtos");
        }
        if (itemPedidoRepository.existsByLojaId(id)) {
            throw new RegraNegocioException("Não é possível excluir uma loja que já recebeu pedidos");
        }

        // Remove as linhas da tabela de junção antes de apagar a loja
        loja.getAjudantes().clear();
        lojaRepository.delete(loja);
    }

    // ----- Relacionamento N:N: ajudantes da loja -----

    @Transactional(readOnly = true)
    public List<UsuarioResumo> listarAjudantes(Long lojaId) {
        return encontrarLoja(lojaId).getAjudantes().stream()
            .map(usuarioMapper::toResumo)
            .toList();
    }

    @Transactional
    public LojaResponse adicionarAjudante(Long lojaId, Long usuarioId) {
        Loja loja = encontrarLoja(lojaId);
        Usuario artesa = encontrarArtesa(usuarioId);

        if (loja.getDona().getId().equals(usuarioId)) {
            throw new RegraNegocioException("A dona da loja não pode ser ajudante da própria loja");
        }
        if (loja.getAjudantes().stream().anyMatch(a -> a.getId().equals(usuarioId))) {
            throw new RegraNegocioException("Esta artesã já é ajudante da loja");
        }

        loja.getAjudantes().add(artesa);
        return lojaMapper.toResponse(loja);
    }

    @Transactional
    public LojaResponse removerAjudante(Long lojaId, Long usuarioId) {
        Loja loja = encontrarLoja(lojaId);
        boolean removido = loja.getAjudantes().removeIf(a -> a.getId().equals(usuarioId));
        if (!removido) {
            throw new RecursoNaoEncontradoException("Esta artesã não é ajudante da loja");
        }
        return lojaMapper.toResponse(loja);
    }

    Loja encontrarLoja(Long id) {
        return lojaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Loja não encontrada"));
    }

    private Usuario encontrarArtesa(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
        if (usuario.getTipo() != TipoUsuario.ARTESA) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST,
                "Somente usuários do tipo ARTESA podem ter ou ajudar em uma loja");
        }
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("A artesã está inativa");
        }
        return usuario;
    }
}
