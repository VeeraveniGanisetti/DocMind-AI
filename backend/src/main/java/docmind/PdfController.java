package docmind;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import docmind.service.DocumentStorageService;
import docmind.service.EmbeddingService;
import docmind.service.PdfService;
import docmind.service.TextChunkService;

@RestController
public class PdfController {
    private static final long MAX_PDF_BYTES = 20L * 1024 * 1024;
    private final DocumentStorageService storage;
    private final PdfService pdfService;
    private final TextChunkService chunkService;
    private final EmbeddingService embeddingService;

    public PdfController(PdfService pdfService, TextChunkService chunkService,
                         EmbeddingService embeddingService, DocumentStorageService storage) {
        this.pdfService = pdfService;
        this.chunkService = chunkService;
        this.embeddingService = embeddingService;
        this.storage = storage;
    }

    @PostMapping("/api/pdf/upload")
    public Map<String, Object> uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        return processPdf(file);
    }

    @PostMapping("/api/pdf/upload-multiple")
    public Map<String, Object> uploadMultiplePdfs(@RequestParam("files") MultipartFile[] files) throws IOException {
        if (files == null || files.length == 0) throw new IllegalArgumentException("Choose at least one PDF.");
        List<Map<String, Object>> results = new ArrayList<>();
        for (MultipartFile file : files) results.add(processPdf(file));
        return Map.of("totalFiles", results.size(), "uploadedFiles", results);
    }

    private Map<String, Object> processPdf(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("The uploaded PDF is empty.");
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf"))
            throw new IllegalArgumentException("Only PDF files are supported.");
        if (file.getSize() > MAX_PDF_BYTES)
            throw new IllegalArgumentException("Each PDF must be 20 MB or smaller.");

        String text = pdfService.extractText(file);
        if (text.isBlank())
            throw new IllegalArgumentException("No selectable text was found. Scanned/image-only PDFs need OCR and are not supported yet.");

        List<String> chunks = chunkService.splitIntoChunks(text);
        if (chunks.isEmpty()) throw new IllegalArgumentException("No readable text could be extracted from this PDF.");
        List<float[]> vectors = embeddingService.generateEmbeddings(chunks);
        storage.saveChunks(filename, chunks, vectors);

        return Map.of("fileName", filename, "totalChunks", chunks.size(),
                "totalEmbeddings", vectors.size(),
                "embeddingDimensions", vectors.isEmpty() ? 0 : vectors.get(0).length);
    }
}
