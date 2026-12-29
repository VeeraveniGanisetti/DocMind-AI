package docmind.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import docmind.entity.DocumentChunk;
import docmind.repository.DocumentChunkRepository;

@Service
public class DocumentStorageService {
    private final DocumentChunkRepository repository;

    public DocumentStorageService(DocumentChunkRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveChunks(String documentName, List<String> chunks, List<float[]> embeddings) {
        if (documentName == null || documentName.isBlank())
            throw new IllegalArgumentException("Document filename is required.");
        if (chunks == null || embeddings == null || chunks.size() != embeddings.size())
            throw new IllegalArgumentException("Chunks and embeddings must have matching counts.");

        repository.deleteByDocumentName(documentName);
        List<DocumentChunk> entities = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            float[] vector = embeddings.get(i);
            if (vector == null || vector.length == 0)
                throw new IllegalArgumentException("An embedding could not be generated for chunk " + i + ".");
            entities.add(new DocumentChunk(documentName, i, chunks.get(i), Arrays.toString(vector)));
        }
        repository.saveAll(entities);
    }
}
