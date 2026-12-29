package docmind.service;

import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfService {
    public String extractText(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            if (document.isEncrypted()) throw new IllegalArgumentException("Password-protected PDFs are not supported.");
            if (document.getNumberOfPages() == 0) throw new IllegalArgumentException("The PDF has no pages.");
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document).replace('\u0000', ' ').trim();
        } catch (org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException ex) {
            throw new IllegalArgumentException("Password-protected PDFs are not supported.", ex);
        } catch (IOException ex) {
            throw new IllegalArgumentException("The file could not be read as a valid PDF.", ex);
        }
    }
}
