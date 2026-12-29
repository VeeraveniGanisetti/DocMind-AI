
package docmind.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public List<float[]> generateEmbeddings(List<String> chunks) {

        List<float[]> embeddings = new ArrayList<>();

        for (String chunk : chunks) {

            float[] vector = embeddingModel.embed(chunk);

            embeddings.add(vector);
        }

        return embeddings;
    }
}
