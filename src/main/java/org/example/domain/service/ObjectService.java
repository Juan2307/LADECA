package org.example.domain.service;

import org.example.domain.dto.request.RequestConsultUsuarioDto;
import org.example.domain.dto.request.RequestSaveAndUpdateUsuarioDto;
import org.example.domain.dto.response.ResponseServiceDto;
import org.springframework.http.ResponseEntity;

public interface ObjectService {

    String saveUsuario(RequestSaveAndUpdateUsuarioDto requestSaveAndUpdateUsuarioDto);

    String updateUsuario(RequestSaveAndUpdateUsuarioDto request);

    ResponseEntity<ResponseServiceDto> consultUsuario(RequestConsultUsuarioDto request);

}
