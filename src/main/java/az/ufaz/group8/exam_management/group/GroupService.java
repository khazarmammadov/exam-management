package az.ufaz.group8.exam_management.group;

import az.ufaz.group8.exam_management.group.dto.GroupRequest;
import az.ufaz.group8.exam_management.group.dto.GroupResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepository;

    public GroupResponse createGroup(GroupRequest request) {
        Group group = Group.builder()
                .groupNumber(request.getGroupNumber())
                .name(request.getName())
                .build();
        Group saved = groupRepository.save(group);
        return mapToResponse(saved);
    }

    public List<GroupResponse> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private GroupResponse mapToResponse(Group group) {
        return GroupResponse.builder()
                .id(group.getId())
                .groupNumber(group.getGroupNumber())
                .name(group.getName())
                .build();
    }
}

