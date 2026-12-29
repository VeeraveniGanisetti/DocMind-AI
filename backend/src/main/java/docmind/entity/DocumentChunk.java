
package docmind.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "document_chunks",
    indexes = {
        @Index(
            name = "idx_document_chunks_document_name",
            columnList = "document_name"
        ),
        @Index(
            name = "idx_document_chunks_document_order",
            columnList = "document_name, chunk_index"
        )
    }
)
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String documentName;

    private int chunkIndex;

    @Column(columnDefinition = "LONGTEXT")
    private String chunkText;

    @Column(columnDefinition = "LONGTEXT")
    private String embedding;

    public DocumentChunk() {
    }

    public DocumentChunk(
            String documentName,
            int chunkIndex,
            String chunkText,
            String embedding) {

        this.documentName = documentName;
        this.chunkIndex = chunkIndex;
        this.chunkText = chunkText;
        this.embedding = embedding;
    }

    public Long getId() {
        return id;
    }

    public String getDocumentName() {
        return documentName;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getChunkText() {
        return chunkText;
    }

    public String getEmbedding() {
        return embedding;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public void setChunkText(String chunkText) {
        this.chunkText = chunkText;
    }

    public void setEmbedding(String embedding) {
        this.embedding = embedding;
    }
}
