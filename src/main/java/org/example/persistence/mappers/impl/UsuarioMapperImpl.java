package org.example.persistence.mappers.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.domain.dto.request.RequestSaveAndUpdateUsuarioDto;
import org.example.domain.dto.response.ResponseUsuarioDto;
import org.example.persistence.entity.UsuarioEntity;
import org.example.persistence.mappers.UsuarioMapper;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

@Slf4j
@Component
public class UsuarioMapperImpl implements UsuarioMapper {

    @Override
    public UsuarioEntity segUsuarioDtoToEntity(RequestSaveAndUpdateUsuarioDto requestSaveAndUpdateUsuarioDto) {

        try {

            log.info("Enter [segUsuarioDtoToEntity]");
            return UsuarioEntity.builder()
                    .usuarioId(requestSaveAndUpdateUsuarioDto.getUsuarioId())
                    .nombre(requestSaveAndUpdateUsuarioDto.getNombre())
                    .apellido(requestSaveAndUpdateUsuarioDto.getApellido())
                    .cedula(requestSaveAndUpdateUsuarioDto.getCedula())
                    .activo(requestSaveAndUpdateUsuarioDto.getActivo())
                    .estadoRegistro(requestSaveAndUpdateUsuarioDto.getEstadoRegistro())
                    .usuarioCreacion(requestSaveAndUpdateUsuarioDto.getUsuarioCreacion())
                    .fechaCreacion(validateDate(requestSaveAndUpdateUsuarioDto.getFechaCreacion(), "yyyy-MM-dd"))
                    .build();

        } catch (Exception parseException) {

            throw new RuntimeException(parseException);

        }

    }

    @Override
    public ResponseUsuarioDto genUsuarioEntityToDto(UsuarioEntity usuarioEntity) {

        log.info("Enter [genUsuarioEntityToDto]");
        return ResponseUsuarioDto.builder()
                .usuarioId(usuarioEntity.getUsuarioId())
                .nombre(usuarioEntity.getNombre())
                .apellido(usuarioEntity.getApellido())
                .cedula(usuarioEntity.getCedula())
                .activo(usuarioEntity.getActivo())
                .estadoRegistro(usuarioEntity.getEstadoRegistro())
                .usuarioCreacion(usuarioEntity.getUsuarioCreacion())
                .fechaCreacion(usuarioEntity.getFechaCreacion().toString())
                .usuarioModificacion(usuarioEntity.getUsuarioUltimaModificacion() != null ? usuarioEntity.getUsuarioUltimaModificacion() : null)
                .fechaModificacion(usuarioEntity.getFechaUltimaModificacion() != null ? usuarioEntity.getFechaUltimaModificacion().toString() : null)
                .build();

    }

    private Date validateDate(String date, String pattern) throws ParseException {

        DateFormat df = new SimpleDateFormat(pattern);

        df.setLenient(false);

        return new Date(df.parse(date).getTime());

    }

}
