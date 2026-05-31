package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleData {

	@Id
	private String articleId;

	private String description;

	private String manufacturerName;

	private String gtin;

	private LocalDateTime createdAt;
}
