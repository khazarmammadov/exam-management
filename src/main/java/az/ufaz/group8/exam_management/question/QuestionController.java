package az.ufaz.group8.exam_management.question;

import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.question.dto.QuestionResponse;
import az.ufaz.group8.exam_management.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
@Tag(name = "Questions", description = "Question management endpoints")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private az.ufaz.group8.exam_management.user.UserRepository userRepository;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Upload questions from PDF", security = @SecurityRequirement(name = "bearerAuth"))
    public List<QuestionResponse> uploadQuestions(
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        User teacher = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return questionService.uploadQuestions(file, teacher);
    }

    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Get my questions", security = @SecurityRequirement(name = "bearerAuth"))
    public List<QuestionResponse> getMyQuestions(
            @AuthenticationPrincipal UserDetails userDetails) {
        User teacher = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userDetails.getUsername()));
        return questionService.getMyQuestions(teacher);
    }
}

