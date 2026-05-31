package edu.jmaycon.flowsim.app.product.dto;

import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;

public record ClassifiedCuratedContent(CuratedContentEntity content, boolean needsSafetyDataSheet) {
}
