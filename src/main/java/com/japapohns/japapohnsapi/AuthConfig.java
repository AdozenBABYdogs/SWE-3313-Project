package com.japapohns.japapohnsapi;

import com.japapohns.japapohnsapi.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Require login for protected endpoints.
 */
@Configuration
public class AuthConfig implements WebMvcConfigurer {

    private final AuthService authService;

    /**
     * Initialize authentication service.
     *
     * @param authService authentication service
     */
    public AuthConfig(AuthService authService){
        this.authService = authService;
    }

    /**
     * Add login checks to protected endpoints.
     *
     * @param registry interceptor settings
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry){

        registry.addInterceptor(new HandlerInterceptor() {

            @Override
            public boolean preHandle(HttpServletRequest request,
                                     HttpServletResponse response,
                                     Object handler){

                if (request.getMethod().equals("OPTIONS")){
                    return true;
                }

                String token = request.getHeader("X-Session-Token");

                authService.requireEmployee(token);

                return true;
            }

        }).addPathPatterns(
                "/api/customers",
                "/api/customers/**",
                "/api/orders",
                "/api/orders/**",
                "/api/payments",
                "/api/payments/**",
                "/api/receipts",
                "/api/receipts/**"
        );
    }
}