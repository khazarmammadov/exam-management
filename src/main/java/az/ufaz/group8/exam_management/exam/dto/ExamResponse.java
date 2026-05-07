package az.ufaz.group8.exam_management.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponse {
    private Long id;
    private String title;
    private Integer durationMinutes;
    private LocalDateTime startTime;
    private String status;
    private Integer questionCount;
}

