package flowsim;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;

@Configuration
@ComponentScan
@EnableAsync
public class FlowSimModule {

	@Bean
	public RestClient restClient() {
		return RestClient.create();
	}
}
