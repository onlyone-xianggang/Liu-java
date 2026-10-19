package cn.iocoder.yudao.module.takeout.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import cn.iocoder.yudao.module.takeout.enums.ApiConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * takeout 模块 Security 配置
 * <p>
 * 顾客端浏览接口（首页/菜系/菜品/店铺/取餐点等）允许匿名访问，与 Controller 上的 {@code @PermitAll} 保持一致。
 * 写操作与个人账户类接口（购物车/订单/领券/积分/店主）仍走默认 authenticated 规则。
 */
@Configuration("takeoutSecurityConfiguration")
public class SecurityConfiguration {

    @Bean("takeoutAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {

            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // Swagger 接口文档
                registry.requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/webjars/**").permitAll()
                        .requestMatchers("/swagger-ui").permitAll()
                        .requestMatchers("/swagger-ui/**").permitAll();
                // Spring Boot Actuator
                registry.requestMatchers("/actuator").permitAll()
                        .requestMatchers("/actuator/**").permitAll();
                // Druid 监控
                registry.requestMatchers("/druid/**").permitAll();
                // RPC 内部调用
                registry.requestMatchers(ApiConstants.PREFIX + "/**").permitAll();

                // 顾客端浏览类 GET（与 @PermitAll 双保险，防止遗漏）
                registry.requestMatchers(HttpMethod.GET, buildAppApi("/takeout/home/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/config/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/category/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/dish/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/announcement/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/week-menu/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/delivery-point/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/merchant/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/ingredient/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/ingredient-album/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/shop-env-album/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/lunch-box/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/comment/page-by-dish")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/coupon/template/**")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/lottery/config")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/lottery/rules")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/lottery/winners")).permitAll()
                        .requestMatchers(HttpMethod.GET, buildAppApi("/takeout/shopkeeper/dish/list")).permitAll()
                        // 支付回调
                        .requestMatchers(HttpMethod.POST, buildAppApi("/takeout/order/update-paid")).permitAll();
            }

        };
    }

}
