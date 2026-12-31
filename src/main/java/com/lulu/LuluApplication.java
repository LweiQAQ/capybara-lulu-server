package com.lulu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** 水豚噜噜点菜 · 后端入口。 */
@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.lulu.mapper")
public class LuluApplication {

  public static void main(String[] args) {
    SpringApplication.run(LuluApplication.class, args);
  }
}