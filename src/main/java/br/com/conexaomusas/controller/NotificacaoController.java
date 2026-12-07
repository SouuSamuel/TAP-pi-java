package br.com.conexaomusas.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.conexaomusas.dto.NotificacaoResponse;
import br.com.conexaomusas.service.NotificacaoService;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @PatchMapping("/{id}/lida")
    public NotificacaoResponse marcarComoLida(@PathVariable Long id) {
        return notificacaoService.marcarComoLida(id);
    }
}
