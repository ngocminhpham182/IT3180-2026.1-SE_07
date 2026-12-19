package com.example.bluemoon.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("""
                                    {
                                      "success": false,
                                      "code": "UNAUTHORIZED",
                                      "message": "Chưa đăng nhập hoặc phiên làm việc đã hết hạn"
                                    }
                                    """);
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("""
                                    {
                                      "success": false,
                                      "code": "FORBIDDEN",
                                      "message": "%s"
                                    }
                                    """.formatted(forbiddenMessage(request.getRequestURI().substring(request.getContextPath().length()))));
                        })
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()

                        // US-29: cấu hình và nhập khoản thu hộ (khai báo trước rule chung /billing-periods/**)
                        .requestMatchers(HttpMethod.GET, "/utility-rates").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.PUT, "/utility-rates/*").hasRole("BQT")
                        .requestMatchers("/utility-rates", "/utility-rates/**").denyAll()
                        .requestMatchers(
                                "/billing-periods/*/utility-charges",
                                "/billing-periods/*/utility-charges/**"
                        ).hasAnyRole("BQT", "ACCOUNTANT")

                        // US-33: góp ý – chỉ cư dân gửi góp ý ở /me/feedbacks, Ban quản trị quản lý/xử lý ở /feedbacks
                        .requestMatchers("/me/feedbacks", "/me/feedbacks/**")
                        .hasRole("RESIDENT")
                        .requestMatchers("/feedbacks", "/feedbacks/**").hasRole("BQT")

                        // US-31, US-32: yêu cầu sửa chữa – cư dân gửi/theo dõi, BQT và Kế toán xử lý
                        .requestMatchers("/me/repair-requests", "/me/repair-requests/**")
                        .hasRole("RESIDENT")
                        .requestMatchers("/repair-requests", "/repair-requests/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")

                        // US-28, US-30: đăng ký gửi xe – cư dân đăng ký, BQT và Kế toán duyệt
                        .requestMatchers("/me/vehicles", "/me/vehicles/**")
                        .hasRole("RESIDENT")
                        .requestMatchers("/vehicles", "/vehicles/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")

                        // US-34, US-35: tổng quan và báo cáo thu phí
                        .requestMatchers(HttpMethod.GET, "/dashboard/**").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/reports/**").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers("/dashboard/**", "/reports/**").denyAll()

                        // US-36: thống kê đợt vận động và biên bản giao nhận
                        .requestMatchers(
                                HttpMethod.GET,
                                "/donation-campaigns/*/statistics",
                                "/donation-campaigns/*/statistics/export",
                                "/donation-campaigns/*/handovers"
                        ).hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/donation-campaigns/*/handover-draft/export").hasRole("BQT")
                        .requestMatchers(HttpMethod.POST, "/donation-campaigns/*/handovers").hasRole("BQT")
                        .requestMatchers(HttpMethod.GET, "/donation-handovers/*", "/donation-handovers/*/export")
                        .hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.PATCH, "/donation-handovers/*/cancel").hasRole("BQT")
                        .requestMatchers("/donation-handovers", "/donation-handovers/**").denyAll()

                        // US-37: báo cáo dân cư cho cơ quan chức năng và Ban quản trị (chỉ đọc)
                        .requestMatchers(HttpMethod.GET, "/authority/reports/**").hasAnyRole("AUTHORITY", "BQT")
                        .requestMatchers("/authority/reports/**").denyAll()

                        // Movements (US-03)
                        .requestMatchers(HttpMethod.POST, "/residents/*/movements").hasRole("BQT")
                        .requestMatchers(HttpMethod.GET, "/residents/*/movements").hasAnyRole("BQT", "ACCOUNTANT")

                        // Quick Search (US-04)
                        .requestMatchers(HttpMethod.GET, "/search").hasAnyRole("BQT", "ACCOUNTANT")

                        .requestMatchers("/users", "/users/**").hasRole("BQT")
                        .requestMatchers("/roles", "/roles/**").hasRole("BQT")

                        // GET apartment: BQT và ACCOUNTANT; ghi: chỉ BQT
                        .requestMatchers(HttpMethod.GET, "/apartments", "/apartments/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.POST, "/apartments", "/apartments/**")
                        .hasRole("BQT")
                        .requestMatchers(HttpMethod.PUT, "/apartments", "/apartments/**")
                        .hasRole("BQT")

                        // GET household: BQT và ACCOUNTANT
                        .requestMatchers(HttpMethod.GET, "/households", "/households/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")

                        // POST household: chỉ BQT
                        .requestMatchers(HttpMethod.POST, "/households")
                        .hasRole("BQT")

                        .requestMatchers(HttpMethod.PUT, "/households/**")
                        .hasRole("BQT")

                        .requestMatchers(HttpMethod.POST, "/households/*/residents")
                        .hasRole("BQT")

                        // Các method khác: chỉ BQT (nếu chưa có quy tắc riêng)
                        .requestMatchers("/households", "/households/**")
                        .hasRole("BQT")

                        .requestMatchers(HttpMethod.GET, "/residents", "/residents/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")

                        .requestMatchers(HttpMethod.PUT, "/residents/**")
                        .hasRole("BQT")

                        .requestMatchers(HttpMethod.DELETE, "/residents/**").hasRole("BQT")

                        .requestMatchers(HttpMethod.POST, "/fee-categories")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.GET, "/fee-categories", "/fee-categories/**")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.PUT, "/fee-categories/**")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.PATCH, "/fee-categories/*/status")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.POST, "/fee-calculation/preview")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.POST, "/billing-periods")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.GET, "/billing-periods", "/billing-periods/**")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/billing-periods/*/generate"
                        ).hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.PUT, "/billing-periods/*")
                        .hasAnyRole("ACCOUNTANT", "BQT")
                        .requestMatchers(HttpMethod.DELETE, "/billing-periods/*")
                        .hasAnyRole("ACCOUNTANT", "BQT")

                        .requestMatchers(HttpMethod.GET, "/billing-periods/*/receivables")
                        .hasAnyRole("BQT", "ACCOUNTANT")

                        .requestMatchers(HttpMethod.PATCH, "/billing-periods/*/status")
                        .hasRole("BQT")

                        .requestMatchers(HttpMethod.POST, "/residents/**").hasRole("BQT")

                        // US-05, US-06
                        .requestMatchers(HttpMethod.GET, "/me/household").hasRole("RESIDENT")
                        .requestMatchers("/me/resident-requests", "/me/resident-requests/**").hasRole("RESIDENT")
                        .requestMatchers("/resident-requests", "/resident-requests/**").hasRole("BQT")

                        // US-21: thông tin chuyển khoản & mã QR tĩnh
                        .requestMatchers(HttpMethod.GET, "/me/payment-info").hasRole("RESIDENT")
                        .requestMatchers(HttpMethod.GET, "/payment-settings/bank-transfer")
                        .hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.PUT, "/payment-settings/bank-transfer")
                        .hasRole("BQT")
                        .requestMatchers("/payment-settings", "/payment-settings/**").denyAll()

                        // US-24, US-25: thông báo thu phí và nhắc nợ theo kỳ
                        .requestMatchers(
                                HttpMethod.POST,
                                "/billing-periods/*/notifications/fee-notices",
                                "/billing-periods/*/notifications/debt-reminders"
                        ).hasAnyRole("ACCOUNTANT", "BQT")

                        // US-26: chỉ Ban quản trị gửi thông báo chung
                        .requestMatchers(HttpMethod.POST, "/notifications/broadcast").hasRole("BQT")

                        // US-24/25/26: lịch sử đợt gửi và gửi lại
                        .requestMatchers(HttpMethod.GET, "/notifications/batches", "/notifications/batches/**")
                        .hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.POST, "/notifications/batches/*/retry")
                        .hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers("/notifications", "/notifications/**").denyAll()

                        // US-27: cư dân xem thông báo của hộ mình
                        .requestMatchers("/me/notifications", "/me/notifications/**").hasRole("RESIDENT")
                        // US-07: Authority residence lookup (read-only)
                        .requestMatchers(HttpMethod.GET, "/authority/**").hasRole("AUTHORITY")

                        // US-15: Cash payments & receipts
                        .requestMatchers(HttpMethod.POST, "/payments/cash").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/payments/receipts", "/payments/receipts/**").hasAnyRole("BQT", "ACCOUNTANT")

                        // US-16: Debt tracking
                        .requestMatchers(HttpMethod.GET, "/billing-periods/*/household-debts").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/billing-periods/*/debt-summary").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/households/*/debt-details").hasAnyRole("BQT", "ACCOUNTANT")

                        // US-17: Resident self-service finance
                        .requestMatchers(HttpMethod.GET, "/me/receivables", "/me/receivables/**").hasRole("RESIDENT")
                        .requestMatchers(HttpMethod.GET, "/me/payments", "/me/payments/**").hasRole("RESIDENT")

                        // US-18: Donation campaigns & records
                        .requestMatchers(HttpMethod.POST, "/donation-campaigns").hasRole("BQT")
                        .requestMatchers(HttpMethod.PUT, "/donation-campaigns/*").hasRole("BQT")
                        .requestMatchers(HttpMethod.PATCH, "/donation-campaigns/*/status").hasRole("BQT")
                        .requestMatchers(HttpMethod.POST, "/donation-campaigns/*/donations").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/donation-campaigns/*/donations").hasAnyRole("BQT", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/donation-campaigns", "/donation-campaigns/*").hasAnyRole("BQT", "ACCOUNTANT", "RESIDENT")
                        .requestMatchers(HttpMethod.GET, "/me/donations").hasRole("RESIDENT")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    /** Thông báo từ chối theo nhóm chức năng (US-34 AC3, US-35 AC4, US-37 AC3). */
    private static String forbiddenMessage(String path) {
        if (path == null) {
            return "Bạn không có quyền thực hiện thao tác này";
        }
        if (path.startsWith("/dashboard")) {
            return "Bạn không có quyền xem tổng quan thu phí toàn chung cư";
        }
        if (path.startsWith("/reports")) {
            return "Bạn không có quyền lập báo cáo thu phí";
        }
        if (path.startsWith("/authority/reports")) {
            return "Bạn không có quyền xem báo cáo dân cư";
        }
        return "Bạn không có quyền thực hiện thao tác này";
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        // Để frontend đọc được tên file và mã truy vết của các endpoint xuất báo cáo.
        configuration.setExposedHeaders(List.of("Content-Disposition", "X-Export-Id", "X-Document-Status"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
