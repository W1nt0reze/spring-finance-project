package ru.drip.spring.finance.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.drip.spring.finance.dto.AddMemberRequest;
import ru.drip.spring.finance.dto.GroupRequest;
import ru.drip.spring.finance.dto.GroupResponse;
import ru.drip.spring.finance.dto.MemberResponse;
import ru.drip.spring.finance.dto.UpdateMemberRoleRequest;
import ru.drip.spring.finance.security.AppPrincipal;
import ru.drip.spring.finance.service.GroupService;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse create(@AuthenticationPrincipal AppPrincipal principal, @Valid @RequestBody GroupRequest request) {
        return groupService.create(principal.userId(), request);
    }

    @GetMapping
    public List<GroupResponse> list(@AuthenticationPrincipal AppPrincipal principal) {
        return groupService.list(principal.userId());
    }

    @GetMapping("/{groupId}")
    public GroupResponse get(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long groupId) {
        return groupService.get(principal.userId(), groupId);
    }

    @PostMapping("/{groupId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse addMember(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long groupId,
                                    @Valid @RequestBody AddMemberRequest request) {
        return groupService.addMember(principal.userId(), groupId, request);
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public void removeMember(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long groupId,
                             @PathVariable Long userId) {
        groupService.removeMember(principal.userId(), groupId, userId);
    }

    @PatchMapping("/{groupId}/members/{userId}/role")
    public MemberResponse updateRole(@AuthenticationPrincipal AppPrincipal principal, @PathVariable Long groupId,
                                     @PathVariable Long userId, @Valid @RequestBody UpdateMemberRoleRequest request) {
        return groupService.updateRole(principal.userId(), groupId, userId, request);
    }
}
