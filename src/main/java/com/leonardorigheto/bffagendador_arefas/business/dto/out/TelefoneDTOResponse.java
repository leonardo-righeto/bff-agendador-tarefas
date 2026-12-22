package com.leonardorigheto.bffagendador_arefas.business.dto.out;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TelefoneDTOResponse {

    private String numero;
    private String ddd;
}
