package az.ufaz.group8.exam_management.result;

import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.result.dto.ExamResultResponse;
import az.ufaz.group8.exam_management.result.dto.SubmitExamRequest;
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
@RequestMapping("/api/results")
@Tag(name = "Results", description = "Exam results management endpoints")
public class ExamResultController {

    @Autowired
    private ExamResultService examResultService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Submit exam answers", security = @SecurityRequirement(name = "bearerAuth"))
    public ExamResultResponse submitExam(
            @RequestBody SubmitExamRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User student = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userDetails.getUsername()));
        return examResultService.submitExam(request, student);
    }

    @GetMapping
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get my exam results", security = @SecurityRequirement(name = "bearerAuth"))
    public List<ExamResultResponse> getMyResults(
            @AuthenticationPrincipal UserDetails userDetails) {
        User student = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userDetails.getUsername()));
        return examResultService.getMyResults(student);
    }

    @GetMapping("/exam/{examId}")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get exam results for all students", security = @SecurityRequirement(name = "bearerAuth"))
    public List<ExamResultResponse> getExamResults(@PathVariable Long examId) {
        return examResultService.getExamResults(examId);
    }
}

