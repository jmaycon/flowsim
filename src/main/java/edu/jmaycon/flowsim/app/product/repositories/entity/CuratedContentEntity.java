package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

// Flattened per GTIN
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuratedContentEntity {

	@Id
	@EmbeddedId
	private CuratedContentId id;

	private String description;

	private String manufacturer;

	private String safetyDataSheet;

	private LocalDateTime createdAt;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	@Embeddable
	public static class CuratedContentId implements Serializable {
		private UUID templateId;
		private String gtin;
	}
}
