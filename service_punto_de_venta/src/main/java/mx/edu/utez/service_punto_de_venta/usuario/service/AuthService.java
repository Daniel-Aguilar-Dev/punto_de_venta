package mx.edu.utez.service_punto_de_venta.usuario.service;

import mx.edu.utez.service_punto_de_venta.usuario.dto.LoginDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.RefreshTokenDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.TokensDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioRespuestaDTO;
import mx.edu.utez.service_punto_de_venta.config.AuthException;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokens) {
        this.usuarios=usuarios; this.passwordEncoder=passwordEncoder; this.jwtService=jwtService; this.refreshTokens=refreshTokens;
    }

    @Transactional
    public TokensDTO login(LoginDTO dto) {
        Usuario usuario = usuarios.findByUsername(dto.getUsername())
                .orElseThrow(() -> new AuthException("Credenciales inválidas"));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AuthException("Cuenta desactivada. Comunícate con el administrador.");
        }
        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new AuthException("Credenciales inválidas");
        }
        return issue(usuario, refreshTokens.create(usuario));
    }

    public TokensDTO refresh(RefreshTokenDTO dto) {
        RefreshTokenService.Rotation rotation;
        try { rotation=refreshTokens.rotate(dto.getRefreshToken()); }
        catch (IllegalArgumentException ex) { throw new AuthException(ex.getMessage()); }
        if(rotation==null) throw new AuthException("Refresh token inválido, expirado o reutilizado; inicia sesión nuevamente");
        return issue(rotation.usuario(),rotation.refreshToken());
    }

    @Transactional
    public void logout(RefreshTokenDTO dto) { refreshTokens.revoke(dto.getRefreshToken()); }

    private TokensDTO issue(Usuario user,String refresh) {
        UsuarioRespuestaDTO response=new UsuarioRespuestaDTO(user.getId(),user.getNombre(),user.getUsername(),
                user.getRol().getNombre(),user.getActivo(),user.getFechaCreacion());
        return new TokensDTO(jwtService.createAccessToken(user),refresh,jwtService.getAccessTokenMs()/1000,response);
    }
}
