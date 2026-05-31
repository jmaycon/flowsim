package edu.jmaycon.flowsim.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class FrameworkConfig {

	@Bean
	public RestClient restClient() {
		return RestClient.create();
	}
}
