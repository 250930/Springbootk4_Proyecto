package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegisterRequestDto;
import com.k4.logitrack.dto.response.AuthResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.UnauthorizedException;
import com.k4.logitrack.mapper.UsuarioMapper;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.JwtService;
import com.k4.logitrack.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto dto) {
        String username = dto.username().trim();
        try {
            //Spring Security busca el usuario (UsuarioDetailsService) y compara la contrasena con BCrypt
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, dto.password()));
        } catch (AuthenticationException e) {
            //Mismo mensaje en los dos casos para no dar pistas
            throw new UnauthorizedException("Usuario o contrasena incorrectos");
        }
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Usuario o contrasena incorrectos"));

        return new AuthResponseDto(jwtService.generarToken(usuario), "Bearer", usuario.getUsername(),
                usuario.getRol(), jwtService.getExpiracionEnMinutos());
    }

    @Override
    @Transactional
    public UsuarioResponseDto registrar(RegisterRequestDto dto) {
        if (usuarioRepository.existsByUsernameIgnoreCase(dto.username().trim()))
            throw new BusinessException("El usuario '" + dto.username().trim() + "' ya esta registrado");
        //La contrasena se guarda cifrada con BCrypt
        Usuario usuario = usuarioMapper.dtoToEntity(dto, passwordEncoder.encode(dto.password()));
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }
}
