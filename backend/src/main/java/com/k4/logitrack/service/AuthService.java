package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegisterRequestDto;
import com.k4.logitrack.dto.response.AuthResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;

public interface AuthService {

    AuthResponseDto login(LoginRequestDto dto);

    UsuarioResponseDto registrar(RegisterRequestDto dto);
}
