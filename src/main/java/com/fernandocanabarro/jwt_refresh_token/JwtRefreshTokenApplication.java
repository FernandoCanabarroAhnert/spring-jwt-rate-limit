package com.fernandocanabarro.jwt_refresh_token;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableCaching
@EnableAspectJAutoProxy
public class JwtRefreshTokenApplication {

	public static void main(String[] args) {
		SpringApplication.run(JwtRefreshTokenApplication.class, args);
	}

}
