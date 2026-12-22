package com.leonardorigheto.bffagendador_arefas.business;


import com.leonardorigheto.bffagendador_arefas.business.dto.out.TarefasDTOResponse;
import com.leonardorigheto.bffagendador_arefas.infrastructure.client.EmailClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailClient emailClient;

    public void enviaEmail(TarefasDTOResponse dto) {
        emailClient.enviarEmail(dto);
    }

}
