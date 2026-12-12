package com.openaula.seguridad;

import com.openaula.config.OpenAulaProperties;
import com.openaula.modelo.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Emite los JWT de OpenAula. Un JWT es como una credencial firmada: el frontend
 * la presenta en cada petición y el backend comprueba la firma sin guardar sesiones.
 */
@Service
public class JwtService {

    public static final String EMISOR = "openaula";

    private final JwtEncoder encoder;
    private final OpenAulaProperties props;

    public JwtService(JwtEncoder encoder, OpenAulaProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public String emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(props.jwtMinutos(), ChronoUnit.MINUTES))
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().getNombre())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }
}
