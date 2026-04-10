package com.waterway.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT (JSON Web Token) 工具类
 * 
 * 提供 JWT 令牌的生成、解析、验证等功能
 * 使用 HMAC-SHA256 签名算法
 * 
 * 主要功能：
 * 1. 生成包含用户信息的 JWT 令牌
 * 2. 解析 JWT 获取声明信息（用户 ID、用户名、角色等）
 * 3. 验证 JWT 的有效性和过期状态
 * 
 * @author Waterway
 * @version 1.0
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 获取签名密钥
     * 使用配置的 secret 字符串生成 HMAC-SHA256 密钥
     * 
     * @return SecretKey 用于签名和验证的密钥对象
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT 访问令牌
     * 
     * @param userId 用户 ID
     * @param username 用户名
     * @param role 用户角色（ADMIN/USER）
     * @return String 生成的 JWT 令牌字符串
     */
    public String generateToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 从 JWT 令牌中解析 Claims（声明信息）
     * 
     * @param token JWT 令牌字符串
     * @return Claims 包含用户信息的声明对象
     * @throws JwtException 当令牌格式错误或签名无效时抛出
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从 JWT 令牌中提取用户名（subject 字段）
     * 
     * @param token JWT 令牌字符串
     * @return String 用户名
     */
    public String getUsernameFromToken(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 从 JWT 令牌中提取用户 ID
     * 
     * @param token JWT 令牌字符串
     * @return Long 用户 ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.get("userId").toString());
    }

    /**
     * 从 JWT 令牌中提取用户角色
     * 
     * @param token JWT 令牌字符串
     * @return String 用户角色（ROLE_ADMIN/ROLE_USER）
     */
    public String getRoleFromToken(String token) {
        return (String) parseToken(token).get("role");
    }

    /**
     * 验证 JWT 令牌是否有效
     * 检查内容包括：签名有效性、令牌格式、是否过期等
     * 
     * @param token JWT 令牌字符串
     * @return boolean true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 检查 JWT 令牌是否已过期
     * 
     * @param token JWT 令牌字符串
     * @return boolean true-已过期，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expDate = parseToken(token).getExpiration();
            return expDate.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
