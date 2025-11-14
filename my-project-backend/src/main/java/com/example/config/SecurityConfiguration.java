package com.example.config;

import com.example.entity.RestBean;
import com.example.entity.vo.response.AuthorizeVO;
import com.example.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
public class SecurityConfiguration {
    @Resource
    JwtUtils jwtUtils;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(conf -> conf    // authorizeHttpRequests定义那些应用需要请求那些不用
                        .requestMatchers("/api/auth/**").permitAll()              // 允许不需要认证的请求
                        .anyRequest().authenticated()                               // 其他请求必须认证

                )
                .formLogin(conf -> conf              //formLogin 配置登录表单
                        .loginProcessingUrl("/api/auth/login")                     //指定登录请求的url
                        .failureHandler(this::onAuthenticationFaiure)              //指定登录失败的处理方法，方法将会处理行为
                        .successHandler(this::onAuthenticationSucess)              //指定登录成功的处理方法，方法将会处理行为
                )
                .logout(conf ->conf                    //logout配置注销
                        .logoutUrl("/api/auth/logout")                          //指定注销请求的地址
                        .logoutSuccessHandler(this::onLogoutSuccess)              //注销成功后的处理方法
                )
                .csrf(AbstractHttpConfigurer::disable)                            //禁用csrf（跨站请求伪造）保护，适用于开发中不需要csrf防护的情况，尤其是在构建restful api时
                .sessionManagement(conf -> conf   //配置会话管理
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))      //指定会话策略为无状态模式，意味着服务器不会存储用户信息
                .build();
    }


    private void onAuthenticationSucess(HttpServletRequest request,
                                        HttpServletResponse httpServletResponse,
                                        Authentication authentication) throws IOException, ServletException {
        httpServletResponse.setContentType("application/json;charset=utf-8");//设置类型为utf-8的格式
        User user = (User) authentication.getPrincipal();  //获取用户登录信息，把返回的对象转换成自己的user类(通常是实现了UserDetails接口的类）。
        String token = jwtUtils.createJwt(user,1,"小明11");
        AuthorizeVO vo = new AuthorizeVO();
        vo.setExpire(jwtUtils.expireTime());
        vo.setRole("");
        vo.setToken(token);
        vo.setUsername("小明");
        httpServletResponse.getWriter().write(RestBean.success(vo).asJsonString());
    }



    private void onAuthenticationFaiure(HttpServletRequest request,
                                        HttpServletResponse httpServletResponse,
                                        AuthenticationException e) throws IOException, ServletException {
        httpServletResponse.setContentType("application/json;charset=utf-8");
        httpServletResponse.getWriter().write(RestBean.failure(401, e.getMessage()).asJsonString());
    }
    private void onLogoutSuccess(HttpServletRequest request,
                                 HttpServletResponse httpServletResponse,
                                 Authentication authentication) throws IOException, ServletException {

    }
}
