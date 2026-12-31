package com.hyrvoai.helpdesk;

import com.hyrvoai.helpdesk.entity.DocumentChunk;
import com.hyrvoai.helpdesk.rag.retrieval.VectorStoreService;
import com.hyrvoai.helpdesk.repository.DocumentChunkRepository;
import com.hyrvoai.helpdesk.repository.DocumentRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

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

}
