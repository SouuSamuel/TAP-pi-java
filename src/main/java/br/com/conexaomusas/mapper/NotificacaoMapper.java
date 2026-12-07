package br.com.conexaomusas.mapper;

import org.springframework.stereotype.Component;

import br.com.conexaomusas.dto.NotificacaoResponse;
import br.com.conexaomusas.entity.Notificacao;

@Component
public class NotificacaoMapper {

    public NotificacaoResponse toResponse(Notificacao n) {
        return new NotificacaoResponse(
            n.getId(),
            n.getUsuario().getId(),
            n.getMensagem(),
            n.isLida(),
            n.getCriadaEm()
        );
    }
}
