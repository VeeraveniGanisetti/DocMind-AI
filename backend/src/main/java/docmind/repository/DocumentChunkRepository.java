package docmind.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import docmind.entity.DocumentChunk;

@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {
    @Query("SELECT DISTINCT d.documentName FROM DocumentChunk d ORDER BY d.documentName")
    List<String> findDistinctDocumentNames();

    List<DocumentChunk> findByDocumentName(String documentName);

    List<DocumentChunk> findByDocumentNameOrderByChunkIndexAsc(String documentName);

    @Modifying
    @Query("DELETE FROM DocumentChunk d WHERE d.documentName = :documentName")
    int deleteByDocumentName(@Param("documentName") String documentName);
}
