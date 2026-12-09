
package mx.edu.utez.service_punto_de_venta.usuario.service;

import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioActualizacionDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioRegistroDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioRespuestaDTO;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Rol;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;
import mx.edu.utez.service_punto_de_venta.usuario.repository.RolRepository;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registrar un usuario
    public UsuarioRespuestaDTO register(UsuarioRegistroDTO dto) {

        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalStateException("El nombre de usuario ya está en uso");
        }

        Rol rol = rolRepository.findByNombre("EMPLEADO")
                .orElseThrow(() -> new IllegalStateException("No existe el rol EMPLEADO; inicializa los roles del sistema"));

        Usuario usuario = new Usuario();

        usuario.setNombre(dto.getNombre());
        usuario.setUsername(dto.getUsername());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setRol(rol);
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        return toResponse(usuario);
    }

    // Obtener todos los usuarios
    @Transactional(readOnly = true)
    public List<UsuarioRespuestaDTO> getAll() {

        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Obtener usuario por id
    @Transactional(readOnly = true)
    public UsuarioRespuestaDTO getById(Long id) {

        Usuario usuario = findUser(id);

        return toResponse(usuario);
    }

    // Actualizar usuario
    public UsuarioRespuestaDTO update(Long id, UsuarioActualizacionDTO dto) {

        Usuario usuario = findUser(id);

        if (!usuario.getUsername().equals(dto.getUsername())
                && usuarioRepository.existsByUsername(dto.getUsername())) {

            throw new IllegalStateException("El nombre de usuario ya está registrado");
        }

        usuario.setNombre(dto.getNombre());
        usuario.setUsername(dto.getUsername());

        usuario = usuarioRepository.save(usuario);

        return toResponse(usuario);
    }

    // Activar o Desactivar usuario
    public UsuarioRespuestaDTO changeStatus(Long id, Boolean activo) {

        Usuario usuario = findUser(id);

        usuario.setActivo(activo);

        usuario = usuarioRepository.save(usuario);

        return toResponse(usuario);
    }

    // Buscar usuario y verificar que exista
    private Usuario findUser(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    // Convertir Entity a DTO
    private UsuarioRespuestaDTO toResponse(Usuario usuario) {

        return new UsuarioRespuestaDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername(),
                usuario.getRol().getNombre(),
                usuario.getActivo(),
                usuario.getFechaCreacion()
        );
    }
}
