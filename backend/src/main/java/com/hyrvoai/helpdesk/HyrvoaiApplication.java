package com.hyrvoai.helpdesk;

import com.hyrvoai.helpdesk.entity.Company;
import com.hyrvoai.helpdesk.entity.DocumentChunk;
import com.hyrvoai.helpdesk.entity.User;
import com.hyrvoai.helpdesk.rag.retrieval.VectorStoreService;
import com.hyrvoai.helpdesk.repository.CompanyRepository;
import com.hyrvoai.helpdesk.repository.DocumentChunkRepository;
import com.hyrvoai.helpdesk.repository.DocumentRepository;
import com.hyrvoai.helpdesk.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class HyrvoaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(HyrvoaiApplication.class, args);
	}

	@Bean
	ApplicationRunner reindexActiveDocuments(
			DocumentRepository documentRepository,
			DocumentChunkRepository documentChunkRepository,
			VectorStoreService vectorStoreService
	) {
		return arguments -> {
			for (var document : documentRepository.findByActiveTrue()) {
				try {
					vectorStoreService.deleteDocumentVectors(document.getId());
					for (DocumentChunk chunk : documentChunkRepository
							.findByDocumentIdOrderByChunkIndexAsc(document.getId())) {
						vectorStoreService.addChunk(chunk.getContent(), document, chunk.getChunkIndex());
					}
				} catch (Exception exception) {
					System.err.println("Could not reindex document " + document.getId() + ": " + exception.getMessage());
				}
			}
		};
	}

	@Bean
	ApplicationRunner seedSupabaseDefaults(
			CompanyRepository companyRepository,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder
	) {
		return arguments -> {
			Company company = companyRepository.findBySlug("hyrvoai-demo")
					.orElseGet(() -> {
						Company newCompany = new Company("HyrvoAI Demo Company", "hyrvoai-demo");
						return companyRepository.save(newCompany);
					});

			if (userRepository.findByEmail("test@hyrvoai.com").isEmpty()) {
				User admin = new User(
						"test@hyrvoai.com",
						passwordEncoder.encode("Hyrvoai2026!"),
						"Test User",
						"ADMIN",
						"GENERAL"
				);
				admin.setCompany(company);
				userRepository.save(admin);
			}
		};
	}

}
