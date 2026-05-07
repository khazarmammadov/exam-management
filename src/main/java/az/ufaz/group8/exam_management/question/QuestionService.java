package az.ufaz.group8.exam_management.question;

import az.ufaz.group8.exam_management.question.dto.QuestionResponse;
import az.ufaz.group8.exam_management.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private PdfParserService pdfParserService;

    public List<QuestionResponse> uploadQuestions(MultipartFile file, User teacher) throws IOException {
        List<Question> parsedQuestions = pdfParserService.parsePdf(file);

        for (Question question : parsedQuestions) {
            question.setTeacher(teacher);
        }

        List<Question> saved = questionRepository.saveAll(parsedQuestions);
        return saved.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<QuestionResponse> getMyQuestions(User teacher) {
        return questionRepository.findByTeacherId(teacher.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private QuestionResponse mapToResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .text(question.getText())
                .optionA(question.getOptionA())
                .optionB(question.getOptionB())
                .optionC(question.getOptionC())
                .optionD(question.getOptionD())
                .build();
    }
}

