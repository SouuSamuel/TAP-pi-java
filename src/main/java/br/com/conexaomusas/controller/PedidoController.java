package br.com.conexaomusas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.conexaomusas.dto.AlterarStatusRequest;
import br.com.conexaomusas.dto.CancelarPedidoRequest;
import br.com.conexaomusas.dto.HistoricoStatusResponse;
import br.com.conexaomusas.dto.PedidoRequest;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.service.PedidoService;
import jakarta.validation.Valid;

/**
 * Pedidos não têm DELETE nem PUT livre: pela regra de negócio um pedido
 * nunca é apagado, ele é cancelado (com motivo) e o histórico fica registrado.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest request) {
        return pedidoService.criar(request);
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }

    @PostMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelarPedidoRequest request) {
        return pedidoService.cancelarPedido(id, request.motivo());
    }

    @PatchMapping("/itens/{itemId}/status")
    public PedidoResponse alterarStatus(
        @PathVariable Long itemId, @Valid @RequestBody AlterarStatusRequest request
    ) {
        return pedidoService.alterarStatusItem(itemId, request);
    }

    @GetMapping("/itens/{itemId}/historico")
    public List<HistoricoStatusResponse> historico(@PathVariable Long itemId) {
        return pedidoService.historicoDoItem(itemId);
    }
}
