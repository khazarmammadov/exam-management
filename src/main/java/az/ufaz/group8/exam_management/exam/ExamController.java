package az.ufaz.group8.exam_management.exam;

import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.exam.dto.ExamCreateRequest;
import az.ufaz.group8.exam_management.exam.dto.ExamResponse;
import az.ufaz.group8.exam_management.user.User;
import az.ufaz.group8.exam_management.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
@Tag(name = "Exams", description = "Exam management endpoints")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Create an exam", security = @SecurityRequirement(name = "bearerAuth"))
    public ExamResponse createExam(
            @RequestBody ExamCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User teacher = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userDetails.getUsername()));
        return examService.createExam(request, teacher);
    }

    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get my exams", security = @SecurityRequirement(name = "bearerAuth"))
    public List<ExamResponse> getMyExams(
            @AuthenticationPrincipal UserDetails userDetails) {
        User teacher = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userDetails.getUsername()));
        return examService.getMyExams(teacher);
    }

    @GetMapping("/group/{groupId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get active exams for my group", security = @SecurityRequirement(name = "bearerAuth"))
    public List<ExamResponse> getExamsForGroup(@PathVariable Long groupId) {
        return examService.getExamsForGroup(groupId);
    }

    @PutMapping("/{examId}/activate")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Activate an exam", security = @SecurityRequirement(name = "bearerAuth"))
    public ExamResponse activateExam(@PathVariable Long examId) {
        return examService.activateExam(examId);
    }

    @PutMapping("/{examId}/finish")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Finish an exam", security = @SecurityRequirement(name = "bearerAuth"))
    public ExamResponse finishExam(@PathVariable Long examId) {
        return examService.finishExam(examId);
    }
}

