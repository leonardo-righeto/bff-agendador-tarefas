package com.leonardorigheto.bffagendador_arefas.business;

import com.leonardorigheto.bffagendador_arefas.business.dto.in.EnderecoDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.LoginRequestDTO;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.TelefoneDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.in.UsuarioDTORequest;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.EnderecoDTOResponse;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.TelefoneDTOResponse;
import com.leonardorigheto.bffagendador_arefas.business.dto.out.UsuarioDTOResponse;
import com.leonardorigheto.bffagendador_arefas.infrastructure.client.UsuarioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioClient usuarioClient;

    public UsuarioDTOResponse salvaUsuario(UsuarioDTORequest usuarioDTO) {

        return usuarioClient.salvaUsuario(usuarioDTO);
    }

    public String loginUsuario(LoginRequestDTO usuarioDTO) {
        return usuarioClient.login(usuarioDTO);

    }

    public UsuarioDTORequest buscarPorEmail(String email, String token) {
        return usuarioClient.buscaUsuarioPorEmail(email, token);
    }


    public void deletarUsuario(String email, String token) {
        usuarioClient.deletarUsuario(email, token);
    }


    public UsuarioDTOResponse atualizarDadosUsuario(String token, UsuarioDTORequest dto) {
        return usuarioClient.atualizaDadosUsuario(dto, token);

    }

    public EnderecoDTOResponse atualizarEndereco(Long idEndereco, EnderecoDTORequest enderecoDTO,
                                                 String token) {
        return usuarioClient.atualizaEndereco(enderecoDTO, idEndereco, token);
    }

    public TelefoneDTOResponse atualizaTelefone(Long idTelefone, TelefoneDTORequest dto, String token) {
        return usuarioClient.atualizaTelefone(dto, idTelefone, token);
    }

    public EnderecoDTOResponse cadastraEndereco(String token, EnderecoDTORequest dto) {
        return usuarioClient.cadastraEndereco(dto, token);
    }

    public TelefoneDTOResponse cadastrarTelefone(String token, TelefoneDTORequest dto) {

        return usuarioClient.cadastraTelefone(dto, token);
    }

}
