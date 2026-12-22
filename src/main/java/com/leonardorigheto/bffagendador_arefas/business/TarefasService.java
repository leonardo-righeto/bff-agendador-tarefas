package com.leonardorigheto.bffagendador_arefas.business;


import com.leonardorigheto.bffagendador_arefas.business.dto.in.TarefasDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.TarefasDTOResponse;
import com.leonardorigheto.bffagendador_arefas.business.enums.StatusNotificacaoEnum;
import com.leonardorigheto.bffagendador_arefas.infrastructure.client.TarefasClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarefasService {

    private final TarefasClient client;

    public TarefasDTOResponse gravarTarefa(String token, TarefasDTORequest dto) {
       return client.gravarTarefas(dto, token);
    }

    public List<TarefasDTOResponse> buscaTarefasPorPeriodo(LocalDateTime dataInicial,
                                                           LocalDateTime dataFinal,
                                                           String token) {
       return client.buscaListaTarefasPorPeriodo(dataInicial, dataFinal,token);
    }

    public List<TarefasDTOResponse> buscaTarefasPorEmail(String token) {
        return client.buscaTarefasPorEmail(token);
    }

    public void deletarTarefaPorId(String id, String token) {
        client.deletaTarefasPorId(id, token);
    }

    public TarefasDTOResponse alteraStatus(StatusNotificacaoEnum status, String id, String token) {
        return client.alteraStatusNotificacao(status, id, token);
    }

    public TarefasDTOResponse updateTarefas(TarefasDTORequest dto, String id, String token) {
        return client.updateTarefas(dto, id, token);
    }
}
