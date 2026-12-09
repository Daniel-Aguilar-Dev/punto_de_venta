package mx.edu.utez.service_punto_de_venta.usuario.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenDTO {
    @NotBlank private String refreshToken;
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
