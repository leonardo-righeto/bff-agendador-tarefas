package com.leonardorigheto.bffagendador_arefas.infrastructure.exceptions;

public class ConflictException extends RuntimeException {
    public ConflictException(String menssagem) {
        super(menssagem);
    }

    public ConflictException(String mensagem, Throwable causa) {
        super(mensagem);
    }
}
