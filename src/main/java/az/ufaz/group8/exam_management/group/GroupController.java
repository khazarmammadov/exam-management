package az.ufaz.group8.exam_management.group;

import az.ufaz.group8.exam_management.group.dto.GroupRequest;
import az.ufaz.group8.exam_management.group.dto.GroupResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@Tag(name = "Groups", description = "Group management endpoints")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @PostMapping
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Create a new group", security = @SecurityRequirement(name = "bearerAuth"))
    public GroupResponse createGroup(@RequestBody GroupRequest request) {
        return groupService.createGroup(request);
    }

    @GetMapping
    @Operation(summary = "Get all groups", security = @SecurityRequirement(name = "bearerAuth"))
    public List<GroupResponse> getAllGroups() {
        return groupService.getAllGroups();
    }
}

