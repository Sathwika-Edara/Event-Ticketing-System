package com.event.ticketing.event_ticketing_system.service;



import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service responsible for all JWT (JSON Web Token) related operations:
 * - Generation of the token
 * - Validation of the token
 * - Extraction of information (claims) from the token
 */
@Service
public class JwtService {

    // Injecting the secret key from application.properties. This key is used to sign the JWT.
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    // Injecting the token expiration time from application.properties.
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Extracts the username (email in our case) from the JWT token.
     *
     * @param token The JWT token.
     * @return The username extracted from the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * A generic method to extract a single claim from the token.
     *
     * @param token          The JWT token.
     * @param claimsResolver A function to resolve the desired claim from the Claims object.
     * @param <T>            The type of the claim.
     * @return The extracted claim.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates a new JWT token for a given UserDetails.
     *
     * @param userDetails The user details for whom the token is to be generated.
     * @return The generated JWT token as a string.
     */
    public String generateToken(UserDetails userDetails) {
        // We can add extra claims (payload data) if needed.
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a new JWT token with extra claims.
     *
     * @param extraClaims Additional claims to be included in the token's payload.
     * @param userDetails The user details.
     * @return The generated JWT token.
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername()) // The subject is the user's unique identifier (email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) // Sign the token with HS256 algorithm
                .compact(); // Build and serialize the token to a string
    }

    /**
     * Validates the JWT token.
     *
     * @param token       The JWT token to validate.
     * @param userDetails The user details to validate against.
     * @return True if the token is valid, false otherwise.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // A token is valid if the username matches and the token has not expired.
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Checks if the token has expired.
     *
     * @param token The JWT token.
     * @return True if the token has expired, false otherwise.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extracts the expiration date from the token.
     *
     * @param token The JWT token.
     * @return The expiration date.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Parses the JWT token and extracts all claims.
     *
     * @param token The JWT token.
     * @return The claims (payload) of the token.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()                       // ✅ correct entry point in 0.13
                .setSigningKey(getSignInKey())     // ✅ replaces setSigningKey
                .build()
                .parseSignedClaims(token)       // ✅ replaces parseClaimsJws
                .getPayload();                  // ✅ replaces getBody
    }


    /**
     * Decodes the Base64 secret key and returns it as a Key object.
     * This key is used for both signing and verifying JWTs.
     *
     * @return The signing key.
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}