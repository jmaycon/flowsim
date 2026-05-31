package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.dto.ValidProduct;
import edu.jmaycon.flowsim.app.product.event.ValidProductCreatedEvent;
import edu.jmaycon.flowsim.app.product.event.PublishedEvent;
import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleGroupEntity;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductGroupMapEntity;
import edu.jmaycon.flowsim.app.product.repositories.repository.ArticleGroupRepository;
import edu.jmaycon.flowsim.app.product.repositories.repository.ProductGroupMapRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PublishingService {

	private final ApplicationEventPublisher eventPublisher;
	private final ArticleGroupRepository articleGroupRepository;
	private final ProductGroupMapRepository productGroupMapRepository;

	@EventListener
	@Async
	public void onProductCreated(ValidProductCreatedEvent event) {
		log.info("Received ProductCreatedEvent. Triggering publishing.");
		List<ProductEntity> products = event.data();
		publishValidOffers(products);
	}

	private void publishValidOffers(List<ProductEntity> products) {
		List<ValidProduct> validProducts = products.stream().map(p -> {
			var mappings = productGroupMapRepository.findAllByProductId(p.getProductId());
			if (mappings.isEmpty()) {
				throw new RuntimeException("Mapping for product " + p.getProductId() + " not found");
			}
			if (mappings.size() > 1) {
				throw new RuntimeException(
						"Mapping for product " + p.getProductId() + " found more than once: " + mappings);
			}
			ProductGroupMapEntity first = mappings.getFirst();
			List<ArticleGroupEntity> articles = articleGroupRepository.findAllByGroupId(first.getGroupId());
			List<String> articleIds = articles.stream().map(ArticleGroupEntity::getArticleId).toList();
			return new ValidProduct(p, articleIds);
		}).toList();
		eventPublisher.publishEvent(PublishedEvent.builder().data(validProducts).build());
	}

	@EventListener
	@Async
	public void onPublished(PublishedEvent event) {
		log.info("Received PublishedEvent {}", event);
	}
}
