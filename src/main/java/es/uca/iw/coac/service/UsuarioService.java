package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.UsuarioRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioService {
    public record Cuenta(String usuario, String nombre, Rol rol) {}
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Cuenta> listar() {
        return usuarios.findAll().stream().map(u -> new Cuenta(u.getUsername(), u.getNombre(), u.getRol())).toList();
    }

    @Transactional
    public void crear(String login, String nombre, Rol rol, String clave) {
        String usuario = texto(login, 50).toLowerCase(Locale.ROOT);
        exigir(usuario.matches("[a-z0-9._-]{3,50}"), "Usa entre 3 y 50 letras sin tilde, números, puntos o guiones.");
        exigir(usuarios.findByUsername(usuario).isEmpty(), "El usuario ya existe.");
        exigir(rol != null, "Selecciona un perfil.");
        exigir(clave != null && clave.strip().length() >= 12 && clave.getBytes(StandardCharsets.UTF_8).length <= 72,
                "La contraseña debe tener al menos 12 caracteres y ocupar como máximo 72 bytes.");
        usuarios.save(new Usuario(usuario, encoder.encode(clave), nombre(nombre), rol));
    }
}
