package com.example.userservice.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class InterceptorAppConfig implements WebMvcConfigurer {

  private final CORSInterceptor corsInterceptor;


  public InterceptorAppConfig(CORSInterceptor corsInterceptor) {
    this.corsInterceptor = corsInterceptor;

  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(corsInterceptor);
  }
}