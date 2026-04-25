package org.example.domain.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.dto.request.RequestConsultUsuarioDto;
import org.example.domain.dto.request.RequestSaveAndUpdateUsuarioDto;
import org.example.domain.dto.response.PageResponseDto;
import org.example.domain.dto.response.ResponseListaUsuarioDto;
import org.example.domain.dto.response.ResponseServiceDto;
import org.example.domain.dto.response.ResponseUsuarioDto;
import org.example.domain.service.ObjectService;
import org.example.exception.server.ApiException;
import org.example.persistence.entity.UsuarioEntity;
import org.example.persistence.mappers.UsuarioMapper;
import org.example.persistence.repository.UsuarioRepository;
import org.example.util.RequestResponseUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * Servicio encargado de la gestión de usuarios.
 * <p>
 * Contiene la lógica de negocio para:
 * - Crear usuario
 * - Actualizar usuario
 * - Consultar usuarios con paginación
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ObjectServiceImpl implements ObjectService {

    //region Private Fields

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final RequestResponseUtils responseUtils;

    //endregion

    //region Public Methods

    /**
     * Método para guardar un nuevo usuario.
     *
     * @param request DTO con la información del usuario
     * @return ID del usuario creado
     */
    @Override
    public String saveUsuario(RequestSaveAndUpdateUsuarioDto request) {

        log.info("# ======================================================");
        log.info("[saveUsuario] Inicio - Procesando creación de usuario");

        // Validación de datos obligatorios
        if (request.getUsuarioCreacion() == null || request.getUsuarioCreacion().isBlank()) {

            log.info("[saveUsuario] Error - UsuarioCreacion es nulo o vacío");
            throw new ApiException(String.valueOf(HttpStatus.BAD_REQUEST.value()), HttpStatus.BAD_REQUEST, "El campo usuarioCreacion es obligatorio");

        }

        // Validación de existencia previa
        usuarioRepository.findById(request.getUsuarioId()).ifPresent(usuario -> {

            log.info("[saveUsuario] Error - Usuario con ID {} ya existe", request.getUsuarioId());
            throw new ApiException(String.valueOf(HttpStatus.CONFLICT.value()), HttpStatus.CONFLICT, "El usuario ya existe");

        });

        // Asignación de fecha de creación
        request.setFechaCreacion(String.valueOf(new java.sql.Date(System.currentTimeMillis())));
        log.info("[saveUsuario] Fecha de creación asignada");

        // Guardado en base de datos
        UsuarioEntity entity = usuarioMapper.segUsuarioDtoToEntity(request);
        UsuarioEntity saved = usuarioRepository.save(entity);

        log.info("[saveUsuario] Usuario creado exitosamente con ID: {}", saved.getUsuarioId());
        return String.valueOf(saved.getUsuarioId());

    }

    /**
     * Método para actualizar un usuario existente.
     *
     * @param request DTO con la información actualizada
     * @return ID del usuario actualizado
     */
    @SneakyThrows
    @Override
    public String updateUsuario(RequestSaveAndUpdateUsuarioDto request) {

        log.info("# ======================================================");
        log.info("[updateUsuario] Inicio - Procesando actualización de usuario");

        // Validación de datos obligatorios
        if (request.getUsuarioModificacion() == null || request.getUsuarioModificacion().isBlank()) {

            log.info("[updateUsuario] Error - UsuarioModificacion es nulo o vacío");
            throw new ApiException(String.valueOf(HttpStatus.BAD_REQUEST.value()), HttpStatus.BAD_REQUEST, "El campo usuarioModificacion es obligatorio");

        }

        // Búsqueda del usuario
        UsuarioEntity entity = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> {

                    log.info("[updateUsuario] Error - Usuario con ID {} no encontrado", request.getUsuarioId());
                    throw new ApiException(String.valueOf(HttpStatus.NOT_FOUND.value()), HttpStatus.NOT_FOUND, "Usuario no encontrado");

                });

        log.info("[updateUsuario] Usuario encontrado - ID: {}", entity.getUsuarioId());

        // Actualización de campos
        entity.setNombre(request.getNombre());
        entity.setApellido(request.getApellido());
        entity.setCedula(request.getCedula());
        entity.setActivo(request.getActivo());
        entity.setEstadoRegistro(request.getEstadoRegistro());
        entity.setUsuarioUltimaModificacion(request.getUsuarioModificacion());
        entity.setFechaUltimaModificacion(new java.sql.Date(System.currentTimeMillis()));

        log.info("[updateUsuario] Datos actualizados, procediendo a guardar");

        // Guardado en base de datos
        UsuarioEntity updated = usuarioRepository.save(entity);

        log.info("[updateUsuario] Usuario actualizado exitosamente con ID: {}", updated.getUsuarioId());
        return String.valueOf(updated.getUsuarioId());

    }

    /**
     * Método para consultar usuarios con paginación.
     *
     * @param request DTO con criterios de búsqueda
     * @return Respuesta estructurada con lista de usuarios y paginación
     */
    @Override
    public ResponseEntity<ResponseServiceDto> consultUsuario(RequestConsultUsuarioDto request) {

        log.info("# ======================================================");
        log.info("[consultUsuario] Inicio - Consulta de usuarios");

        // Configuración de paginación
        Pageable pageable = PageRequest.of(
                request.getPage().getPage() - 1,
                request.getPage().getSize()
        );

        log.info("[consultUsuario] Parámetros de paginación - página: {}, tamaño: {}",
                request.getPage().getPage(),
                request.getPage().getSize());

        // Consulta a base de datos
        Page<UsuarioEntity> pageResult = usuarioRepository.getInformationBasic(
                request.getUsuarioId(),
                request.getCedula(),
                request.getEstado(),
                pageable
        );

        log.info("[consultUsuario] Total registros encontrados: {}", pageResult.getTotalElements());

        // Validación de resultados
        if (pageResult.isEmpty()) {

            log.info("[consultUsuario] Sin resultados para los filtros enviados");
            throw new ApiException(String.valueOf(HttpStatus.NOT_FOUND.value()), HttpStatus.NOT_FOUND, "No se encontraron usuarios");

        }

        // Mapeo de entidades a DTO
        List<ResponseUsuarioDto> usuarios = pageResult.getContent()
                .stream()
                .map(usuarioMapper::genUsuarioEntityToDto)
                .toList();

        log.info("[consultUsuario] Mapeo de entidades a DTO completado");

        // Construcción de objeto de paginación
        PageResponseDto pageDto = new PageResponseDto(
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.getNumber()
        );

        // Construcción de respuesta final
        ResponseListaUsuarioDto result = new ResponseListaUsuarioDto(pageDto, usuarios);

        log.info("[consultUsuario] Respuesta construida exitosamente");
        return ResponseEntity.status(HttpStatus.OK.value()).body(responseUtils.construirRespuesta(HttpStatus.OK.value(), HttpStatus.OK.getReasonPhrase(), result));

    }

    //endregion

}
