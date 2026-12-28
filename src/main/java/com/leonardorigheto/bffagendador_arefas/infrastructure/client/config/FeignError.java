package com.leonardorigheto.bffagendador_arefas.infrastructure.client.config;

import com.leonardorigheto.bffagendador_arefas.infrastructure.exceptions.BusinessException;
import com.leonardorigheto.bffagendador_arefas.infrastructure.exceptions.ConflictException;
import com.leonardorigheto.bffagendador_arefas.infrastructure.exceptions.ResourceNotFoundException;
import com.leonardorigheto.bffagendador_arefas.infrastructure.exceptions.UnauthorizedException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class FeignError implements ErrorDecoder {
    @Override
    public Exception decode(String s, Response response) {
        switch (response.status()) {
            case 409:
                return new ConflictException("Erro - Atributo já existente");
            case 403:
                return new ResourceNotFoundException("Atributo não encontrado");
            case 401:
                return new UnauthorizedException("Erro - Usuário não autorizado");
            default:
                return new BusinessException("Erro de servidor");
        }
    }
}
