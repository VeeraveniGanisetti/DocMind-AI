
package docmind.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TextChunkService {

    private static final int CHUNK_SIZE = 800;
    private static final int OVERLAP = 100;

    public List<String> splitIntoChunks(String text) {

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        // Preserve line breaks and paragraph structure
        String cleanedText = text
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replaceAll("[\\t ]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        int start = 0;

        while (start < cleanedText.length()) {

            int end = Math.min(start + CHUNK_SIZE,
                               cleanedText.length());

            if (end < cleanedText.length()) {

                // Prefer paragraph boundaries
                int paragraphBreak =
                        cleanedText.lastIndexOf("\n\n", end);

                // Otherwise prefer line boundaries
                int lineBreak =
                        cleanedText.lastIndexOf("\n", end);

                // Otherwise use a word boundary
                int space =
                        cleanedText.lastIndexOf(" ", end);

                if (paragraphBreak > start + CHUNK_SIZE / 2) {
                    end = paragraphBreak;
                } else if (lineBreak > start + CHUNK_SIZE / 2) {
                    end = lineBreak;
                } else if (space > start) {
                    end = space;
                }
            }

            String chunk = cleanedText.substring(start, end).trim();

            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end >= cleanedText.length()) {
                break;
            }

            start = Math.max(start + 1, end - OVERLAP);
        }

        return chunks;
    }
}
