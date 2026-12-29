
package docmind.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import docmind.entity.DocumentChunk;
import docmind.repository.DocumentChunkRepository;

@Service
public class SimilaritySearchService {

    private static final Logger logger =
            LoggerFactory.getLogger(SimilaritySearchService.class);

    private final DocumentChunkRepository repository;
    private final EmbeddingService embeddingService;

    public SimilaritySearchService(
            DocumentChunkRepository repository,
            EmbeddingService embeddingService) {

        this.repository = repository;
        this.embeddingService = embeddingService;
    }

    public List<DocumentChunk> searchSimilarChunks(
            String question,
            String documentName,
            int topK) {

        long totalStart = System.nanoTime();

        // Step 1: Generate question embedding
        long embeddingStart = System.nanoTime();

        List<float[]> questionEmbeddings =
                embeddingService.generateEmbeddings(
                        List.of(question));

        if (questionEmbeddings == null
                || questionEmbeddings.isEmpty()) {

            logger.error("Question embedding generation failed.");
            return List.of();
        }

        float[] questionVector = questionEmbeddings.get(0);

        long embeddingEnd = System.nanoTime();

        // Step 2: Fetch document chunks from MySQL
        long databaseStart = System.nanoTime();

        List<DocumentChunk> documentChunks =
                repository.findByDocumentName(documentName);

        long databaseEnd = System.nanoTime();

        if (documentChunks == null || documentChunks.isEmpty()) {

            logger.warn("No chunks found for document: {}",
                    documentName);

            return List.of();
        }

        // Step 3: Calculate cosine similarity
        long similarityStart = System.nanoTime();

        List<ChunkScore> scoredChunks = new ArrayList<>();

        for (DocumentChunk chunk : documentChunks) {

            float[] chunkVector =
                    parseEmbedding(chunk.getEmbedding());

            float similarity =
                    cosineSimilarity(questionVector, chunkVector);

            scoredChunks.add(
                    new ChunkScore(chunk, similarity));
        }

        // Step 4: Sort by highest similarity
        scoredChunks.sort(
                Comparator.comparingDouble(
                        ChunkScore::score).reversed());

        long similarityEnd = System.nanoTime();

        // Step 5: Select top K chunks
        List<DocumentChunk> results =
                scoredChunks.stream()
                        .limit(Math.max(0, topK))
                        .map(ChunkScore::chunk)
                        .toList();

        long totalEnd = System.nanoTime();

        // Step 6: Performance logs
        logger.info("========== SEARCH PERFORMANCE ==========");

        logger.info("Document: {}", documentName);
        logger.info("Total document chunks: {}",
                documentChunks.size());

        logger.info("Question embedding time: {} ms",
                (embeddingEnd - embeddingStart) / 1_000_000);

        logger.info("Database retrieval time: {} ms",
                (databaseEnd - databaseStart) / 1_000_000);

        logger.info("Similarity calculation time: {} ms",
                (similarityEnd - similarityStart) / 1_000_000);

        logger.info("Retrieved chunks: {}", results.size());

        logger.info("Total search time: {} ms",
                (totalEnd - totalStart) / 1_000_000);

        logger.info("========================================");

        // Step 7: Log similarity scores
        logger.info("========== SIMILARITY SCORES ==========");

        logger.info("Question: {}", question);

        for (ChunkScore result : scoredChunks) {

            logger.info(
                    "Chunk Index: {} | Similarity Score: {}",
                    result.chunk().getChunkIndex(),
                    result.score());
        }

        logger.info("=======================================");

        return results;
    }

    // Stores chunk and its similarity score
    private record ChunkScore(
            DocumentChunk chunk,
            float score) {
    }

    // Convert stored embedding string into float array
    private float[] parseEmbedding(String embedding) {

        if (embedding == null || embedding.isBlank()) {
            return new float[0];
        }

        String cleaned =
                embedding.replace("[", "")
                        .replace("]", "")
                        .trim();

        if (cleaned.isEmpty()) {
            return new float[0];
        }

        String[] values = cleaned.split(",");

        float[] vector = new float[values.length];

        try {

            for (int i = 0; i < values.length; i++) {

                vector[i] =
                        Float.parseFloat(values[i].trim());
            }

        } catch (NumberFormatException exception) {

            logger.error("Invalid stored embedding format.",
                    exception);

            return new float[0];
        }

        return vector;
    }

    // Calculate cosine similarity between two vectors
    private float cosineSimilarity(float[] a, float[] b) {

        if (a.length != b.length || a.length == 0) {
            return 0;
        }

        float dotProduct = 0;
        float magnitudeA = 0;
        float magnitudeB = 0;

        for (int i = 0; i < a.length; i++) {

            dotProduct += a[i] * b[i];

            magnitudeA += a[i] * a[i];

            magnitudeB += b[i] * b[i];
        }

        if (magnitudeA == 0 || magnitudeB == 0) {
            return 0;
        }

        return (float) (
                dotProduct /
                (Math.sqrt(magnitudeA) *
                 Math.sqrt(magnitudeB))
        );
    }
}
