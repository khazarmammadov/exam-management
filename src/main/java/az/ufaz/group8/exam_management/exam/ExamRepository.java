package az.ufaz.group8.exam_management.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByTeacherId(Long teacherId);
    List<Exam> findByGroupId(Long groupId);
    List<Exam> findByGroupIdAndStatus(Long groupId, ExamStatus status);
}

