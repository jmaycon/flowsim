package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.event.ArticlesGroupedEvent;
import edu.jmaycon.flowsim.app.product.event.FeatureSelectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import static edu.jmaycon.flowsim.framework.engine.ProcessingUtils.simulateProcessingTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class FeaturesService {

	private final ApplicationEventPublisher eventPublisher;

	@EventListener
	@Async
	public void onArticlesGrouped(ArticlesGroupedEvent event) {
		log.info("Received ArticlesGroupedEvent. Triggering features extraction.");
		eventPublisher.publishEvent(FeatureSelectedEvent.builder().data(event.data()).build());
	}
}
