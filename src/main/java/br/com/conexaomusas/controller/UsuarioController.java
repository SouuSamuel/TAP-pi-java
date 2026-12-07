package br.com.conexaomusas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.conexaomusas.dto.NotificacaoResponse;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.dto.UsuarioRequest;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.service.NotificacaoService;
import br.com.conexaomusas.service.PedidoService;
import br.com.conexaomusas.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;
    private final NotificacaoService notificacaoService;

    public UsuarioController(
        UsuarioService usuarioService,
        PedidoService pedidoService,
        NotificacaoService notificacaoService
    ) {
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
        this.notificacaoService = notificacaoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.cadastrar(request);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
    }

    /** Navegação 1:N Usuario -> Pedidos. */
    @GetMapping("/{id}/pedidos")
    public List<PedidoResponse> pedidos(@PathVariable Long id) {
        return pedidoService.listarPorCliente(id);
    }

    /** Navegação 1:N Usuario -> Notificações. */
    @GetMapping("/{id}/notificacoes")
    public List<NotificacaoResponse> notificacoes(@PathVariable Long id) {
        return notificacaoService.listarPorUsuario(id);
    }
}
