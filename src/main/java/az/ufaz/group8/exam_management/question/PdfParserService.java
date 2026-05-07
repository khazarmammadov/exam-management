package az.ufaz.group8.exam_management.question;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfParserService {

    public List<Question> parsePdf(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        PDDocument document = Loader.loadPDF(bytes);
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();

        List<Question> questions = new ArrayList<>();

        // Pattern: Question 1: (text)\nA) (optionA)\nB) (optionB)\nC) (optionC)\nD) (optionD)\nAnswer: (A|B|C|D)
        Pattern pattern = Pattern.compile(
                "Question\\s+\\d+:\\s*(.+?)\\s*A\\)\\s*(.+?)\\s*B\\)\\s*(.+?)\\s*C\\)\\s*(.+?)\\s*D\\)\\s*(.+?)\\s*Answer:\\s*([ABCD])",
                Pattern.DOTALL | Pattern.MULTILINE
        );

        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            String questionText = matcher.group(1).trim();
            String optionA = matcher.group(2).trim();
            String optionB = matcher.group(3).trim();
            String optionC = matcher.group(4).trim();
            String optionD = matcher.group(5).trim();
            String correctAnswer = matcher.group(6);

            Question question = Question.builder()
                    .text(questionText)
                    .optionA(optionA)
                    .optionB(optionB)
                    .optionC(optionC)
                    .optionD(optionD)
                    .correctAnswer(correctAnswer.charAt(0))
                    .build();

            questions.add(question);
        }

        return questions;
    }
}



