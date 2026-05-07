package az.ufaz.group8.exam_management.exam;

import az.ufaz.group8.exam_management.exception.BadRequestException;
import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.exam.dto.ExamCreateRequest;
import az.ufaz.group8.exam_management.exam.dto.ExamResponse;
import az.ufaz.group8.exam_management.group.Group;
import az.ufaz.group8.exam_management.group.GroupRepository;
import az.ufaz.group8.exam_management.question.Question;
import az.ufaz.group8.exam_management.question.QuestionRepository;
import az.ufaz.group8.exam_management.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private QuestionRepository questionRepository;

    public ExamResponse createExam(ExamCreateRequest request, User teacher) {
        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found with id: " + request.getGroupId()));

        if (request.getQuestionIds().isEmpty()) {
            throw new BadRequestException("Exam must contain at least one question");
        }

        Set<Question> questions = new HashSet<>(questionRepository.findAllById(request.getQuestionIds()));

        if (questions.size() != request.getQuestionIds().size()) {
            throw new BadRequestException("Some questions were not found");
        }

        Exam exam = Exam.builder()
                .title(request.getTitle())
                .teacher(teacher)
                .group(group)
                .durationMinutes(request.getDurationMinutes())
                .startTime(request.getStartTime())
                .questions(questions)
                .status(ExamStatus.INACTIVE)
                .build();

        Exam saved = examRepository.save(exam);
        return mapToResponse(saved);
    }

    public List<ExamResponse> getMyExams(User teacher) {
        return examRepository.findByTeacherId(teacher.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ExamResponse> getExamsForGroup(Long groupId) {
        return examRepository.findByGroupIdAndStatus(groupId, ExamStatus.ACTIVE).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ExamResponse activateExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + examId));

        if (exam.getStatus() == ExamStatus.FINISHED) {
            throw new BadRequestException("Cannot activate a finished exam");
        }

        exam.setStatus(ExamStatus.ACTIVE);
        Exam saved = examRepository.save(exam);
        return mapToResponse(saved);
    }

    public ExamResponse finishExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + examId));

        if (exam.getStatus() == ExamStatus.INACTIVE) {
            throw new BadRequestException("Cannot finish an inactive exam");
        }

        exam.setStatus(ExamStatus.FINISHED);
        Exam saved = examRepository.save(exam);
        return mapToResponse(saved);
    }

    private ExamResponse mapToResponse(Exam exam) {
        return ExamResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .durationMinutes(exam.getDurationMinutes())
                .startTime(exam.getStartTime())
                .status(exam.getStatus().toString())
                .questionCount(exam.getQuestions().size())
                .build();
    }
}

