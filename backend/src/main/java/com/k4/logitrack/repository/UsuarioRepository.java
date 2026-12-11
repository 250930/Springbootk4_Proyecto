package com.k4.logitrack.repository;

import com.k4.logitrack.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    //Usado en el login y para saber quien es el usuario logueado
    Optional<Usuario> findByUsername(String username);

    //Para no repetir el username en el registro
    boolean existsByUsernameIgnoreCase(String username);
}
