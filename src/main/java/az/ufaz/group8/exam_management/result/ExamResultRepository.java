package az.ufaz.group8.exam_management.result;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {
    List<ExamResult> findByExamId(Long examId);
    Optional<ExamResult> findByExamIdAndStudentId(Long examId, Long studentId);
}

