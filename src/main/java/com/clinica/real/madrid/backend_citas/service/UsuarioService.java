package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.dto.UsuarioRegistroRequest;
import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Pais;
import com.clinica.real.madrid.backend_citas.model.Usuario;
import com.clinica.real.madrid.backend_citas.model.Rol;
import com.clinica.real.madrid.backend_citas.repository.PaisRepository;
import com.clinica.real.madrid.backend_citas.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private CitaService citaService; // ⚡ Se agrega

    // 🔹 Listar todos los usuarios
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // 🔹 Obtener usuario por ID
    public Usuario obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario con ID " + id + " no encontrado"));
    }

    // 🔹 Registrar usuario
    public Usuario registrarUsuario(UsuarioRegistroRequest request) {

        // Validaciones obligatorias
        if (request.getNombre() == null || request.getNombre().isBlank() ||
            request.getApellido() == null || request.getApellido().isBlank() ||
            request.getCorreo() == null || request.getCorreo().isBlank() ||
            request.getContrasena() == null || request.getContrasena().isBlank() ||
            request.getTelefono() == null || request.getTelefono().isBlank() ||
            request.getFechaNacimiento() == null ||
            request.getDni() == null || request.getDni().isBlank() ||
            request.getPaisId() == null) {
            throw new BadRequestException("Todos los campos son obligatorios");
        }

        // Validar correo único
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new BadRequestException("Ya existe un usuario con ese correo");
        }

        // Validar DNI único
        if (usuarioRepository.existsByDni(request.getDni())) {
            throw new BadRequestException("Ya existe un usuario con ese DNI");
        }

        // Buscar país
        Pais pais = paisRepository.findById(request.getPaisId())
                .orElseThrow(() -> new ResourceNotFoundException("País no encontrado"));

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCorreo(request.getCorreo());
        usuario.setTelefono(request.getTelefono());
        usuario.setFechaNacimiento(request.getFechaNacimiento());
        usuario.setDni(request.getDni());
        usuario.setPais(pais);

        // Encriptar contraseña
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));

        // Asignar rol PACIENTE por defecto
        usuario.setRol(Rol.PACIENTE);

        return usuarioRepository.save(usuario);
    }

    // 🔹 Eliminar usuario
    @Transactional
    public void eliminarUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario con ID " + id + " no existe");
        }

        // 1️⃣ Borrar historiales de las citas de este usuario
        citaService.eliminarHistorialesPorUsuario(id);

        // 2️⃣ Borrar citas de este usuario
        citaService.eliminarPorUsuario(id);

        // 3️⃣ Finalmente borrar usuario
        usuarioRepository.deleteById(id);
    }


    // 🔹 Autenticación (login)
    public Optional<Usuario> autenticarUsuario(String correo, String contrasenaPlain) {
        Optional<Usuario> opt = usuarioRepository.findByCorreo(correo);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            if (passwordEncoder.matches(contrasenaPlain, u.getContrasena())) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }
}
