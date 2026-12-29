package docmind;

import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import docmind.service.RagService;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    private final RagService ragService;
    public RagController(RagService ragService) { this.ragService = ragService; }

    @PostMapping("/ask")
    public Map<String, String> askQuestion(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        String documentName = request.get("documentName");
        if (question == null || question.isBlank())
            throw new IllegalArgumentException("Please enter a question.");
        if (documentName == null || documentName.isBlank())
            throw new IllegalArgumentException("Please select a PDF document first.");
        return Map.of("answer", ragService.askQuestion(question.trim(), documentName.trim()));
    }
}
