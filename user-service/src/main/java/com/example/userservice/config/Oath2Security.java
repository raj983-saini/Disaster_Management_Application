package com.example.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class Oath2Security {

@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
       security.cors().and()
               .csrf().disable()
               .authorizeHttpRequests(authorizeRequest ->{
                   authorizeRequest.requestMatchers("/","error","Oauth2")
                           .permitAll()
                           .anyRequest().permitAll();
               } );
       return security.build();

}

    @Bean
    public RestTemplate restTemplate(){
    return new RestTemplate();
    }



}
