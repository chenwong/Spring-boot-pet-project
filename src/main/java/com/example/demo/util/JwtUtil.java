package com.example.demo.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtUtil {

    // 从配置文件读取密钥，默认值为 "your-secret-key-your-secret-key-your-secret-key"
    @Value("${jwt.secret:your-secret-key-your-secret-key-your-secret-key}")
    private String secret;

    @Value("${jwt.expiration:86400000}") // 默认1天（毫秒）
    private long expiration;

    /**
     * 生成 JWT Token
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        // 添加自定义声明
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("created", now);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return !isTokenExpired(token);
        } catch (SecurityException e) {
            log.error("JWT 签名验证失败: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("无效的 JWT Token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT Token 已过期: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("不支持的 JWT Token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT 声明为空: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 判断 Token 是否过期
     */
    public boolean isTokenExpired(String token) {
        Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 获取 Token 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }

    /**
     * 刷新 Token（重新生成）
     */
    public String refreshToken(String token) {
        String username = getUsernameFromToken(token);
        return generateToken(username);
    }

    /**
     * 解析 Token
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取签名密钥（确保密钥长度至少256位）
     */
    private SecretKey getSigningKey() {
        // 如果密钥太短，进行填充处理
        String key = secret;
        if (key.length() < 32) {
            key = String.format("%-32s", key).replace(' ', '0');
        }
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    // ============ 静态方法版本（如果不使用 Spring 注入） ============

    private static final String STATIC_SECRET = "your-256-bit-secret-your-256-bit-secret";
    private static final long STATIC_EXPIRATION = 86400000; // 1天

    private static SecretKey getStaticSigningKey() {
        return Keys.hmacShaKeyFor(STATIC_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 静态方法：生成 Token（不需要 Spring 注入时使用）
     */
    public static String generateTokenStatic(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + STATIC_EXPIRATION);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getStaticSigningKey(), Jwts.SIG.HS256)
                .compact();
    }
}
