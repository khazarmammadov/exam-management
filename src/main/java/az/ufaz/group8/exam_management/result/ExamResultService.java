package az.ufaz.group8.exam_management.result;

import az.ufaz.group8.exam_management.exception.BadRequestException;
import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.exam.Exam;
import az.ufaz.group8.exam_management.exam.ExamRepository;
import az.ufaz.group8.exam_management.exam.ExamStatus;
import az.ufaz.group8.exam_management.question.Question;
import az.ufaz.group8.exam_management.result.dto.ExamResultResponse;
import az.ufaz.group8.exam_management.result.dto.SubmitExamRequest;
import az.ufaz.group8.exam_management.user.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExamResultService {

    @Autowired
    private ExamResultRepository examResultRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public ExamResultResponse submitExam(SubmitExamRequest request, User student) {
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + request.getExamId()));

        if (exam.getStatus() != ExamStatus.ACTIVE) {
            throw new BadRequestException("Exam is not active. Current status: " + exam.getStatus());
        }

        if (examResultRepository.findByExamIdAndStudentId(exam.getId(), student.getId()).isPresent()) {
            throw new BadRequestException("You have already submitted this exam");
        }

        int score = calculateScore(exam, request.getAnswers());

        try {
            String answersJson = objectMapper.writeValueAsString(request.getAnswers());

            ExamResult result = ExamResult.builder()
                    .exam(exam)
                    .student(student)
                    .answers(answersJson)
                    .score(score)
                    .submittedAt(LocalDateTime.now())
                    .build();

            ExamResult saved = examResultRepository.save(result);
            return mapToResponse(saved);
        } catch (IOException e) {
            throw new BadRequestException("Error processing exam submission: " + e.getMessage());
        }
    }

    public List<ExamResultResponse> getMyResults(User student) {
        List<ExamResult> results = examResultRepository.findAll().stream()
                .filter(r -> r.getStudent().getId().equals(student.getId()))
                .collect(Collectors.toList());

        return results.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ExamResultResponse> getExamResults(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new ResourceNotFoundException("Exam not found with id: " + examId);
        }

        return examResultRepository.findByExamId(examId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private int calculateScore(Exam exam, Map<Long, String> answers) {
        if (exam.getQuestions().isEmpty()) {
            throw new BadRequestException("Exam has no questions");
        }

        int correctCount = 0;

        for (Question question : exam.getQuestions()) {
            String studentAnswer = answers.get(question.getId());
            if (studentAnswer != null && studentAnswer.equals(question.getCorrectAnswer().toString())) {
                correctCount++;
            }
        }

        return (int) Math.round((double) correctCount / exam.getQuestions().size() * 100);
    }

    private ExamResultResponse mapToResponse(ExamResult result) {
        return ExamResultResponse.builder()
                .id(result.getId())
                .examTitle(result.getExam().getTitle())
                .score(result.getScore())
                .submittedAt(result.getSubmittedAt())
                .build();
    }
}

