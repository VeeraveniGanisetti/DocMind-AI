
package docmind;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {

    private final ChatClient chatClient;

    public AiController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/api/ai-test")
    public String testAI() {

        return chatClient.prompt()
                .user("Introduce yourself in one sentence.")
                .call()
                .content();
    }
}
