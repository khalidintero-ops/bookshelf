package com.interno.bookshelf;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication
@EnableConfigurationProperties(BookProperties.class)
public class BookShelfApplication {

	public static void main(String[] args) {
		try {
			SpringApplication.run(BookShelfApplication.class, args);
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	@Bean
	CommandLineRunner displayProperties(
			BookProperties properties,
			Environment environment) {

		return args -> {
			System.out.println(properties);
			System.out.println(
					"Active profiles: " +
							Arrays.toString(environment.getActiveProfiles())
			);
		};
	}

	@Bean
	@ConditionalOnProperty(
			prefix = "book.cache",
			name = "enabled",
			havingValue = "true",
			matchIfMissing = true
	)
	BookCache bookCache() {
		return new BookCache();
	}

}

/*						Simplified Spring Boot startup sequence:

1. Create the application context
   Boot prepares the Spring container.
2. Register and create beans
   Configuration classes, dependencies and configuration properties are processed.
3. Refresh the application context
   The container completes its initialization.
4. Execute ApplicationRunner and CommandLineRunner
   Your displayProperties() runner is invoked.
5. Application continues running or exits

   In your current non-web application, there is nothing keeping the process alive, so it exits after startup.*/