package com.example.nfc_payment_back.config; // 適切なパッケージ名に合わせる

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration // Spring設定クラスであることを示す
@EnableWebSecurity // Web Securityを有効にする
public class SecurityConfig {

    @Bean // Spring BeanとしてSecurityFilterChainを定義
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // ★重要: デモ用。CSRF保護を無効化 (本番では適切に設定)★
            .cors(cors -> cors.configurationSource(corsConfigurationSource())) // ★CORS設定を適用★
            .authorizeHttpRequests(authorize -> authorize
                // ★ここを修正します: 一時的にすべてのリクエストを許可 (デバッグ用)★
                .requestMatchers("/api/**", "/ws/**").permitAll()
                .anyRequest().permitAll()
            );
        return http.build(); // SecurityFilterChainを構築
    }

    // CORS 設定を定義する Bean
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // ★許可するオリジン（Next.jsフロントエンドのURL）を設定★
        configuration.setAllowedOrigins(List.of("http://localhost:3001"));
        // ★許可するHTTPメソッド (OPTIONS も含む)★
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // ★許可するヘッダー (全て許可)★
        configuration.setAllowedHeaders(List.of("*"));
        // ★クレデンシャル（Cookie, 認証ヘッダー）の送信を許可★
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 全てのパスにこのCORS設定を適用
        return source;
    }
}