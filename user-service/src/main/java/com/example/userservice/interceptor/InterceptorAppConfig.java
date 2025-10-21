package com.example.userservice.interceptor;

import com.example.shared_lib.constants.AccessList;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class InterceptorAppConfig implements WebMvcConfigurer {

  private final CORSInterceptor corsInterceptor;
  private final ValidateTokenInterceptor validateTokenInterceptor;
  private final ValidateNgoTokenInterceptor validateNgoTokenInterceptor;
  private final ValidateVolunteerTokenInterceptor validateVolunteerTokenInterceptor;

  public InterceptorAppConfig(CORSInterceptor corsInterceptor, ValidateTokenInterceptor validateTokenInterceptor, ValidateNgoTokenInterceptor validateNgoTokenInterceptor, ValidateVolunteerTokenInterceptor validateVolunteerTokenInterceptor) {
    this.corsInterceptor = corsInterceptor;
    this.validateTokenInterceptor = validateTokenInterceptor;
      this.validateNgoTokenInterceptor = validateNgoTokenInterceptor;
      this.validateVolunteerTokenInterceptor = validateVolunteerTokenInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(corsInterceptor);
    registry.addInterceptor(validateTokenInterceptor)
            .addPathPatterns(AccessList.USER_TOKEN_INCLUDE_ENDPOINTS)
        .excludePathPatterns(AccessList.USER_TOKEN_EXCLUDE_ENDPOINTS);
    registry.addInterceptor(validateNgoTokenInterceptor)
            .addPathPatterns(AccessList.NGO_TOKEN_INCLUDE_ENDPOINTS)
            .excludePathPatterns(AccessList.NGO_TOKEN_EXCLUDE_ENDPOINTS);
    registry.addInterceptor(validateVolunteerTokenInterceptor)
            .addPathPatterns(AccessList.VOLUNTEER_TOKEN_INCLUDE_ENDPOINTS)
            .excludePathPatterns(AccessList.VOLUNTEER_TOKEN_EXCLUDE_ENDPOINTS);
  }
}