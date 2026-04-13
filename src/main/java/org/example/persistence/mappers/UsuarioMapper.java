package org.example.persistence.mappers;

import org.example.domain.dto.request.RequestSaveAndUpdateUsuarioDto;
import org.example.domain.dto.response.ResponseUsuarioDto;
import org.example.persistence.entity.UsuarioEntity;

public interface UsuarioMapper {

    UsuarioEntity segUsuarioDtoToEntity(RequestSaveAndUpdateUsuarioDto requestSaveAndUpdateUsuarioDto);

    ResponseUsuarioDto genUsuarioEntityToDto(UsuarioEntity usuarioEntity);

}
