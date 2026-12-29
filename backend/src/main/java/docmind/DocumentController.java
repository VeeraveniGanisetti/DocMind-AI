
package docmind;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import docmind.repository.DocumentChunkRepository;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentChunkRepository repository;

    public DocumentController(DocumentChunkRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<String> getAllDocuments() {
        return repository.findDistinctDocumentNames();
    }
    @DeleteMapping("/{documentName}")
    @Transactional
    public Map<String, String> deleteDocument(
            @PathVariable String documentName) {

        repository.deleteByDocumentName(documentName);

        return Map.of(
                "message",
                "Document deleted successfully: " + documentName
        );
    }
}
