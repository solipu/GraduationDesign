package com.waterway.config;

import com.waterway.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * Spring Security 配置类
 * 
 * 负责配置整个应用的安全策略，包括：
 * 1. 密码编码器 - 使用 BCrypt 加密算法
 * 2. HTTP 安全策略 - 配置请求授权规则
 * 3. JWT 认证过滤器 - 解析和验证 JWT 令牌
 * 4. CORS 跨域配置 - 允许前端跨域访问
 * 
 * @author Waterway
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 配置密码编码器 Bean
     * 使用 BCrypt 强哈希函数加密用户密码
     * 
     * @return BCryptPasswordEncoder 实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置 Spring Security 过滤链
     * 
     * 安全策略说明：
     * - 禁用 CSRF（因为使用 JWT 无状态认证）
     * - 启用 CORS 跨域支持
     * - 会话策略设为 STATELESS（不创建 Session）
     * - 授权规则：
     *   - /auth/** : 允许所有用户访问（登录注册接口）
     *   - /file/** : 允许所有用户访问（文件预览接口）
     *   - /admin/** : 仅限 ADMIN 角色访问
     *   - 其他所有接口：需要认证后才能访问
     * - 添加 JWT 认证过滤器到过滤器链
     * - 配置异常处理（未授权/权限不足的响应）
     * 
     * @param http HttpSecurity 对象
     * @return SecurityFilterChain 安全过滤链
     * @throws Exception 可能的异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .cors().configurationSource(corsConfigurationSource())
            .and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/auth/**").permitAll()
                .antMatchers("/file/**").permitAll()
                .antMatchers("/uploads/**").permitAll()
                .antMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling()
                .authenticationEntryPoint((req, resp, ex) -> {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.getWriter().write("{\"code\":401,\"message\":\"未授权，请先登录\"}");
                })
                .accessDeniedHandler((req, resp, ex) -> {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.getWriter().write("{\"code\":403,\"message\":\"权限不足\"}");
                });
        return http.build();
    }

    /**
     * 配置 JWT 认证过滤器 Bean
     * 
     * 过滤器功能：
     * 1. 从请求头提取 Authorization 字段
     * 2. 验证 Bearer Token 格式
     * 3. 调用 JwtUtils 验证 token 有效性
     * 4. 解析 token 获取用户名和角色信息
     * 5. 将认证信息存入 SecurityContext
     * 6. 放行请求到后续过滤器
     * 
     * @return OncePerRequestFilter JWT 认证过滤器实例
     */
    @Bean
    public OncePerRequestFilter jwtAuthenticationFilter() {
        return new OncePerRequestFilter() {
            /**
             * 过滤器核心逻辑
             * 
             * @param request HTTP 请求对象
             * @param response HTTP 响应对象
             * @param chain 过滤器链
             * @throws ServletException Servlet 异常
             * @throws IOException IO 异常
             */
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                // 从请求头获取 Authorization 字段
                String header = request.getHeader("Authorization");
                // 验证 Bearer Token 格式
                if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
                    String token = header.substring(7);
                    // 验证 token 有效性
                    if (jwtUtils.validateToken(token)) {
                        // 解析 token 获取声明信息
                        Claims claims = jwtUtils.parseToken(token);
                        String username = claims.getSubject();
                        String role = (String) claims.get("role");
                        // 构建认证令牌
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                username, null,
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                        );
                        // 将认证信息存入安全上下文
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
                // 放行请求到下一个过滤器
                chain.doFilter(request, response);
            }
        };
    }

    /**
     * 配置 CORS 跨域源 Bean
     * 
     * 跨域配置说明：
     * - 允许所有来源的跨域请求（生产环境建议指定具体域名）
     * - 允许所有 HTTP 方法（GET/POST/PUT/DELETE 等）
     * - 允许所有请求头
     * - 允许携带凭证信息（Cookie/Authorization 头等）
     * 
     * @return CorsConfigurationSource CORS 配置源实例
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
