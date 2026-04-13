package org.example.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.example.domain.dto.request.RequestConsultUsuarioDto;
import org.example.domain.dto.request.RequestSaveAndUpdateUsuarioDto;
import org.example.domain.dto.response.ResponseServiceDto;
import org.example.domain.service.ObjectService;
import org.example.util.RequestResponseUtils;
import org.example.util.validation.HeaderValidation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador REST para la gestión de usuarios.
 */
@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "${server.config.cors}")
@RequiredArgsConstructor
public class ObjectController {

    //region Private Fields

    //  Componente encargado de validar headers obligatorios
    private final HeaderValidation headerValidation;

    // Servicio de negocio para gestión de usuarios
    private final ObjectService objectService;

    // Utilidad para construir respuestas estándar
    private final RequestResponseUtils responseUtils;

    //endregion

    //region Public Methods

    /**
     * Endpoint para crear un usuario.
     * <p>
     * Flujo:
     * 1. Valida headers obligatorios
     * 2. Ejecuta lógica de negocio
     * 3. Retorna respuesta estandarizada
     *
     * @param request DTO con datos del usuario
     * @param headers headers HTTP de la petición
     * @return ResponseEntity con estructura estándar
     */
    @Operation(
            summary = "Crear usuario",
            description = "Permite registrar un nuevo usuario en el sistema"
    )
    @Parameters(value = {
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-RqUID", schema = @Schema(type = "string"), description = "header X-RqUID Id de request para efectos de traza y correlacion de transacciones", example = "1"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-Channel", schema = @Schema(type = "string"), description = "header X-Channel canal desde donde se consume el servicio", example = "FGN"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-CompanyId", schema = @Schema(type = "string"), description = "header X-CompanyId Nombre o identificador de la compañia que realiza el consumo del servicio", example = "0098"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-IPAddr", schema = @Schema(type = "string"), description = "header X-IPAddr Ip desde donde se consume el servicio para efecto de trazas", example = "127.0.0.1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-IdentSerialNum", schema = @Schema(type = "string"), description = "header X-IdentSerialNum numero identificacion del afiliado para efectos de traza", example = "1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-GovIssueIdentType", schema = @Schema(type = "string"), description = "header X-GovIssueIdentType tipo de identificacion del afiliado para efectos de traza", example = "CC"),
    })
    @ApiResponses(value = {

            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = """
                                            {
                                                "status": {
                                                    "statusCode": 201,
                                                    "statusDescription": "Created"
                                                },
                                                "data": {
                                                    "message": "USR0011"
                                                }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida - datos incorrectos o faltantes",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 400,
                                                "statusDescription": "Bad Request"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Conflicto - el usuario ya existe",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 409,
                                                "statusDescription": "Conflict"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 500,
                                                "statusDescription": "Internal Server Error"
                                              }
                                            }
                                            """
                            )
                    )
            ),

    })
    @PostMapping(value = "/v1/crear", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResponseServiceDto> saveUsuario(
            @Valid @RequestBody RequestSaveAndUpdateUsuarioDto request,
            @RequestHeader HttpHeaders headers) {

        // Validación de headers obligatorios
        headerValidation.validateHeaders(headers);

        // Lógica de negocio
        String result = objectService.saveUsuario(request);

        // Construcción de respuesta
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", result);

        return ResponseEntity
                .status(HttpStatus.CREATED.value())
                .body(responseUtils.construirRespuesta(
                        HttpStatus.CREATED.value(),
                        HttpStatus.CREATED.getReasonPhrase(),
                        responseBody
                ));

    }


    /**
     * Endpoint para actualizar un usuario existente.
     *
     * @param request DTO con datos actualizados
     * @param headers headers HTTP
     * @return respuesta estandarizada
     */
    @SneakyThrows
    @Operation(summary = "Actualizar usuario")
    @Parameters(value = {
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-RqUID", schema = @Schema(type = "string"), description = "header X-RqUID Id de request para efectos de traza y correlacion de transacciones", example = "1"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-Channel", schema = @Schema(type = "string"), description = "header X-Channel canal desde donde se consume el servicio", example = "FGN"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-CompanyId", schema = @Schema(type = "string"), description = "header X-CompanyId Nombre o identificador de la compañia que realiza el consumo del servicio", example = "0098"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-IPAddr", schema = @Schema(type = "string"), description = "header X-IPAddr Ip desde donde se consume el servicio para efecto de trazas", example = "127.0.0.1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-IdentSerialNum", schema = @Schema(type = "string"), description = "header X-IdentSerialNum numero identificacion del afiliado para efectos de traza", example = "1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-GovIssueIdentType", schema = @Schema(type = "string"), description = "header X-GovIssueIdentType tipo de identificacion del afiliado para efectos de traza", example = "CC"),
    })
    @ApiResponses(value = {

            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario actualizado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = """
                                            {
                                                "status": {
                                                    "statusCode": 200,
                                                    "statusDescription": "OK"
                                                },
                                                "data": {
                                                    "message": "USR001"
                                                }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida - datos incorrectos o faltantes",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 400,
                                                "statusDescription": "Bad Request"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 404,
                                                "statusDescription": "Not Found"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 500,
                                                "statusDescription": "Internal Server Error"
                                              }
                                            }
                                            """
                            )
                    )
            ),

    })
    @PutMapping(value = "/v1/actualizar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResponseServiceDto> updateUsuario(
            @Valid @RequestBody RequestSaveAndUpdateUsuarioDto request,
            @RequestHeader HttpHeaders headers) {

        // Validación de headers obligatorios
        headerValidation.validateHeaders(headers);

        // Lógica de negocio
        String result = objectService.updateUsuario(request);

        // Construcción de respuesta
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", result);

        return ResponseEntity
                .status(HttpStatus.OK.value())
                .body(responseUtils.construirRespuesta(
                        HttpStatus.OK.value(),
                        HttpStatus.OK.getReasonPhrase(),
                        responseBody
                ));

    }


    /**
     * Endpoint para consultar usuarios con filtros y paginación.
     *
     * @param request DTO con criterios de búsqueda
     * @param headers headers HTTP
     * @return lista de usuarios en formato estándar
     */
    @Operation(summary = "Consultar usuarios")
    @Parameters(value = {
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-RqUID", schema = @Schema(type = "string"), description = "header X-RqUID Id de request para efectos de traza y correlacion de transacciones", example = "1"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-Channel", schema = @Schema(type = "string"), description = "header X-Channel canal desde donde se consume el servicio", example = "FGN"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-CompanyId", schema = @Schema(type = "string"), description = "header X-CompanyId Nombre o identificador de la compañia que realiza el consumo del servicio", example = "0098"),
            @Parameter(in = ParameterIn.HEADER, required = true, name = "X-IPAddr", schema = @Schema(type = "string"), description = "header X-IPAddr Ip desde donde se consume el servicio para efecto de trazas", example = "127.0.0.1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-IdentSerialNum", schema = @Schema(type = "string"), description = "header X-IdentSerialNum numero identificacion del afiliado para efectos de traza", example = "1"),
            @Parameter(in = ParameterIn.HEADER, name = "X-GovIssueIdentType", schema = @Schema(type = "string"), description = "header X-GovIssueIdentType tipo de identificacion del afiliado para efectos de traza", example = "CC"),
    })
    @ApiResponses(value = {

            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta Exitoso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 200,
                                                "statusDescription": "OK"
                                              },
                                              "data": {
                                                "page": {
                                                  "totalElement": 1,
                                                  "totalPage": 1,
                                                  "actualPage": 0
                                                },
                                                "usuario": [
                                                  {
                                                    "usuarioId": "USR001",
                                                    "nombre": "Carlos",
                                                    "apellido": "Gómez",
                                                    "cedula": 12345678,
                                                    "activo": "S",
                                                    "estadoRegistro": "ACTIVO",
                                                    "usuarioCreacion": "ADMIN",
                                                    "usuarioModificacion": "ADMIN",
                                                    "fechaCreacion": "2024-01-15",
                                                    "fechaModificacion": "2024-06-10"
                                                  }
                                                ]
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida - datos incorrectos o faltantes",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 400,
                                                "statusDescription": "Bad Request"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontraron resultados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 404,
                                                "statusDescription": "Not Found"
                                              }
                                            }
                                            """
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ResponseServiceDto.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "status": {
                                                "statusCode": 500,
                                                "statusDescription": "Internal Server Error"
                                              }
                                            }
                                            """
                            )
                    )
            ),

    })
    @PostMapping(value = "/v1/consultar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResponseServiceDto> consultUsuario(
            @Valid @RequestBody RequestConsultUsuarioDto request,
            @RequestHeader HttpHeaders headers) {

        // Validación de headers obligatorios
        headerValidation.validateHeaders(headers);

        // Lógica de negocio
        return objectService.consultUsuario(request);

    }

    //endregion

}
