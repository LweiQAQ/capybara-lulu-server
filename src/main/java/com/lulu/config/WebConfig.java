package com.lulu.config;

import com.lulu.security.AuthInterceptor;
import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

  private final AuthInterceptor authInterceptor;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(authInterceptor).addPathPatterns("/**");
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
        .allowedOriginPatterns("*")
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("*")
        .maxAge(86400);
  }

  /** 把上传目录（默认 ./uploads）暴露为 /files/** 静态资源。 */
  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    Path uploads = Paths.get("uploads").toAbsolutePath();
    String location = "file:" + uploads.toString().replace('\\', '/') + "/";
    registry.addResourceHandler("/files/**").addResourceLocations(location);
  }
}