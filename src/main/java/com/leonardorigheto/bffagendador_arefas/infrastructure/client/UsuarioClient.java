package com.leonardorigheto.bffagendador_arefas.infrastructure.client;

import com.leonardorigheto.bffagendador_arefas.business.dto.in.EnderecoDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.LoginRequestDTO;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.TelefoneDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.UsuarioDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.EnderecoDTOResponse;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.TelefoneDTOResponse;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.UsuarioDTOResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "usuarios", url = "${usuario.url}")
public interface UsuarioClient {

    @GetMapping
    UsuarioDTORequest buscaUsuarioPorEmail(@RequestParam("email") String email,
                                           @RequestHeader(name = "Authorization", required = false) String token);

    @PostMapping
    UsuarioDTOResponse salvaUsuario(@RequestBody UsuarioDTORequest usuarioDTO);

    @PostMapping("/login")
    String login(@RequestBody LoginRequestDTO usuarioDTO);


    @DeleteMapping("/{email}")
    void deletarUsuario(@PathVariable String email,
                        @RequestHeader("Authorization") String token);

    @PutMapping
    UsuarioDTOResponse atualizaDadosUsuario(@RequestBody UsuarioDTORequest dto,
                                            @RequestHeader("Authorization") String token);

    @PutMapping("/endereco")
    EnderecoDTOResponse atualizaEndereco(@RequestBody EnderecoDTORequest dto,
                                        @RequestParam("id") Long id,
                                        @RequestHeader("Authorization") String token);

    @PutMapping("/telefone")
    TelefoneDTOResponse atualizaTelefone(@RequestBody TelefoneDTORequest dto,
                                        @RequestParam("id") Long id,
                                        @RequestHeader("Authorization") String token);

    @PostMapping("/endereco")
    EnderecoDTOResponse cadastraEndereco(@RequestBody EnderecoDTORequest dto,
                                         @RequestHeader("Authorization") String token);

    @PostMapping("/telefone")
    TelefoneDTOResponse cadastraTelefone(@RequestBody TelefoneDTORequest dto,
                                         @RequestHeader("Authorization") String token);

}
