package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.configuracion.seguridad.SeguridadConfig;
import com.ecomerce.configuracion.seguridad.SeguridadPropiedades;
import com.ecomerce.dtos.response.SesionResponse;
import com.ecomerce.modelos.Usuario;
import com.ecomerce.servicios.interfaces.otros.IAlmacenTemporal;
import com.ecomerce.servicios.interfaces.otros.ITokenServicio;
import com.ecomerce.utilidades.TokenUtil;
import java.time.Instant;
import java.util.Optional;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenServicio implements ITokenServicio {

    private static final String PREFIJO = "refresh:";

    private final JwtEncoder encoder;
    private final IAlmacenTemporal almacen;
    private final SeguridadPropiedades propiedades;

    public TokenServicio(
            JwtEncoder encoder, IAlmacenTemporal almacen, SeguridadPropiedades propiedades) {
        this.encoder = encoder;
        this.almacen = almacen;
        this.propiedades = propiedades;
    }

    @Override
    public SesionResponse crearSesion(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant tokenVence = ahora.plus(propiedades.duracionToken());
        JwtClaimsSet datos =
                JwtClaimsSet.builder()
                        .subject(usuario.getId().toString())
                        .issuedAt(ahora)
                        .expiresAt(tokenVence)
                        .claim(SeguridadConfig.CLAIM_ROL, usuario.getRol().name())
                        .build();
        String token =
                encoder.encode(
                                JwtEncoderParameters.from(
                                        JwsHeader.with(MacAlgorithm.HS256).build(), datos))
                        .getTokenValue();

        String refreshToken = TokenUtil.generar();
        almacen.guardar(
                PREFIJO + TokenUtil.hash(refreshToken),
                usuario.getId().toString(),
                propiedades.duracionRefresh());

        return new SesionResponse(
                token,
                tokenVence,
                refreshToken,
                ahora.plus(propiedades.duracionRefresh()),
                usuario.getEmail(),
                usuario.getRol());
    }

    @Override
    public Optional<Long> consumirRefreshToken(String refreshToken) {
        return almacen.consumir(PREFIJO + TokenUtil.hash(refreshToken)).map(Long::valueOf);
    }
}
