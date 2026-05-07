package az.ufaz.group8.exam_management.group;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "groups")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_number", nullable = false, unique = true)
    private String groupNumber;

    @Column(nullable = false)
    private String name;
}

