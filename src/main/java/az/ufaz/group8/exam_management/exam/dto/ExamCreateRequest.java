package az.ufaz.group8.exam_management.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamCreateRequest {
    private String title;
    private Long groupId;
    private Integer durationMinutes;
    private LocalDateTime startTime;
    private Set<Long> questionIds;
}

