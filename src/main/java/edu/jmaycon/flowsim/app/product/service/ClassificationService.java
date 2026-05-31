package edu.jmaycon.flowsim.app.product.service;

import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleData;
import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;
import edu.jmaycon.flowsim.app.product.dto.ClassifiedCuratedContent;
import edu.jmaycon.flowsim.app.product.event.ArticleDataCreatedEvent;
import edu.jmaycon.flowsim.app.product.event.CuratedContentClassifiedEvent;
import edu.jmaycon.flowsim.app.product.event.CuratedContentCreatedEvent;
import edu.jmaycon.flowsim.app.product.event.ArticleDataClassifiedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static edu.jmaycon.flowsim.framework.engine.ProcessingUtils.simulateProcessingTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClassificationService {

	private static final double SIMILARITY_THRESHOLD = 0.85;
	private static final Set<String> HAZARDOUS_KEYWORDS = Set.of("chemical", "alcool", "alcohol", "acid", "toxic",
			"flammable");
	private final JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();

	private final ApplicationEventPublisher eventPublisher;

	@EventListener
	@Async
	public void onCuratedContentCreated(CuratedContentCreatedEvent event) {
		log.info("Received CuratedContentCreatedEvent. Triggering internal classification.");
		List<CuratedContentEntity> contentList = event.data();
		List<ClassifiedCuratedContent> classifiedContent = getClassifiedCuratedContents(contentList);

		eventPublisher.publishEvent(CuratedContentClassifiedEvent.builder().data(classifiedContent).build());
	}

	@EventListener
	@Async
	public void onArticleDataCreated(ArticleDataCreatedEvent event) {
		log.info("Received ArticleDataCreatedEvent. Triggering internal classification.");
		ArticleData result = event.data();
		eventPublisher.publishEvent(ArticleDataClassifiedEvent.builder().data(result)
				.needsSafetDataSheet(needsSafetyDataSheet(result.getDescription())).build());
	}

	private List<ClassifiedCuratedContent> getClassifiedCuratedContents(List<CuratedContentEntity> contentList) {
		List<ClassifiedCuratedContent> classifiedCuratedContentList = new ArrayList<>();
		for (CuratedContentEntity content : contentList) {
			boolean missingSafetDataSheet = isMissingSafetDataSheet(content);
			ClassifiedCuratedContent classifiedCuratedContent = new ClassifiedCuratedContent(content,
					missingSafetDataSheet);
			classifiedCuratedContentList.add(classifiedCuratedContent);
		}
		return classifiedCuratedContentList;
	}

	private boolean isMissingSafetDataSheet(CuratedContentEntity content) {
		return needsSafetyDataSheet(content.getDescription())
				&& (content.getSafetyDataSheet() == null || content.getSafetyDataSheet().isEmpty());
	}

	private boolean needsSafetyDataSheet(String description) {
		if (description == null || description.isEmpty()) {
			return false;
		}

		String[] words = description.toLowerCase().split("\\W+");

		for (String word : words) {
			if (word.isEmpty())
				continue;

			for (String keyword : HAZARDOUS_KEYWORDS) {
				if (similarity.apply(word, keyword) >= SIMILARITY_THRESHOLD) {
					return true;
				}
			}
		}
		return false;
	}
}
