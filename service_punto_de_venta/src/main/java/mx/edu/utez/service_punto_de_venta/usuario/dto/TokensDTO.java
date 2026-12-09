package mx.edu.utez.service_punto_de_venta.usuario.dto;

public class TokensDTO {
    private final String tokenType = "Bearer";
    private final String accessToken;
    private final String refreshToken;
    private final long expiresIn;
    private final UsuarioRespuestaDTO usuario;
    public TokensDTO(String accessToken, String refreshToken, long expiresIn, UsuarioRespuestaDTO usuario) {
        this.accessToken = accessToken; this.refreshToken = refreshToken; this.expiresIn = expiresIn; this.usuario = usuario;
    }
    public String getTokenType() { return tokenType; }
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public long getExpiresIn() { return expiresIn; }
    public UsuarioRespuestaDTO getUsuario() { return usuario; }
}
