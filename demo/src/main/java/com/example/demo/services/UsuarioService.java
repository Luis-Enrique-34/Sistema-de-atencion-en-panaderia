package com.example.demo.services;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Rol;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PedidoRepository pedidoRepository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findAllByOrderByRoleAscNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NegocioException("El usuario no existe."));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new NegocioException("El usuario no existe."));
    }

    @Transactional(readOnly = true)
    public boolean usernameEnUso(String username, Long id) {
        String limpio = username.trim();
        return id == null
                ? repository.existsByUsername(limpio)
                : repository.existsByUsernameAndIdNot(limpio, id);
    }

    @Transactional(readOnly = true)
    public boolean emailEnUso(String email, Long id) {
        String limpio = email.trim().toLowerCase();
        return id == null
                ? repository.existsByEmail(limpio)
                : repository.existsByEmailAndIdNot(limpio, id);
    }

    @Transactional
    public Usuario guardar(Usuario usuario) {
        usuario.setUsername(usuario.getUsername().trim());
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        usuario.setNombre(usuario.getNombre().trim());

        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            if (usuario.getId() == null) {
                throw new NegocioException("La contraseña es obligatoria.");
            }
            usuario.setPassword(obtener(usuario.getId()).getPassword());
        } else {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        if (usuario.getTelefono() != null && usuario.getTelefono().isBlank()) {
            usuario.setTelefono(null);
        }
        if (usuario.getDireccion() != null && usuario.getDireccion().isBlank()) {
            usuario.setDireccion(null);
        }
        return repository.save(usuario);
    }

    @Transactional
    public Usuario registrar(Usuario usuario) {
        usuario.setId(null);
        usuario.setRole(Rol.CLIENTE);
        usuario.setActivo(true);
        return guardar(usuario);
    }

    @Transactional
    public void cambiarEstado(Long id, String usernameActual) {
        Usuario usuario = obtener(id);
        if (usuario.getUsername().equals(usernameActual)) {
            throw new NegocioException("No puedes desactivar tu propia cuenta.");
        }
        usuario.setActivo(!usuario.isActivo());
    }

    @Transactional
    public void eliminar(Long id, String usernameActual) {
        Usuario usuario = obtener(id);
        if (usuario.getUsername().equals(usernameActual)) {
            throw new NegocioException("No puedes eliminar tu propia cuenta.");
        }
        if (pedidoRepository.existsByClienteId(id)) {
            throw new NegocioException(usuario.getNombre() + " tiene pedidos registrados. Desactívalo en lugar de eliminarlo.");
        }
        repository.delete(usuario);
    }
}
