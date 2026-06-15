package ru.drip.spring.finance.service;

import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.drip.spring.finance.dto.AddMemberRequest;
import ru.drip.spring.finance.dto.GroupRequest;
import ru.drip.spring.finance.dto.GroupResponse;
import ru.drip.spring.finance.dto.MemberResponse;
import ru.drip.spring.finance.dto.UpdateMemberRoleRequest;
import ru.drip.spring.finance.exception.BusinessRuleException;
import ru.drip.spring.finance.exception.NotFoundException;
import ru.drip.spring.finance.model.FamilyGroup;
import ru.drip.spring.finance.model.GroupMember;
import ru.drip.spring.finance.model.GroupRole;
import ru.drip.spring.finance.repository.FamilyGroupRepository;
import ru.drip.spring.finance.repository.GroupMemberRepository;

@Service
public class GroupService {
    private final FamilyGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;

    public GroupService(FamilyGroupRepository groupRepository, GroupMemberRepository memberRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public GroupResponse create(Long ownerId, GroupRequest request) {
        FamilyGroup group = new FamilyGroup();
        group.setName(request.name());
        group.setOwnerId(ownerId);
        FamilyGroup saved = groupRepository.save(group);

        memberRepository.save(ownerMembership(saved.getId(), ownerId));
        return toResponse(saved);
    }

    private GroupMember ownerMembership(Long groupId, Long ownerId) {
        GroupMember owner = new GroupMember();
        owner.setGroupId(groupId);
        owner.setUserId(ownerId);
        owner.setRoleInGroup(GroupRole.OWNER);
        return owner;
    }

    public List<GroupResponse> list(Long userId) {
        return memberRepository.findByUserId(userId).stream()
                .map(member -> groupRepository.findById(member.getGroupId())
                        .orElseThrow(() -> new NotFoundException("Group not found")))
                .map(this::toResponse)
                .toList();
    }

    public GroupResponse get(Long userId, Long groupId) {
        requireMember(userId, groupId);
        return toResponse(findGroup(groupId));
    }

    @Transactional
    public MemberResponse addMember(Long actorId, Long groupId, AddMemberRequest request) {
        requireAdmin(actorId, groupId);
        if (memberRepository.existsByGroupIdAndUserId(groupId, request.userId())) {
            throw new BusinessRuleException("User is already a group member");
        }
        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setUserId(request.userId());
        member.setRoleInGroup(roleOrMember(request.role()));
        return toMemberResponse(memberRepository.save(member));
    }

    @Transactional
    public void removeMember(Long actorId, Long groupId, Long userId) {
        requireAdmin(actorId, groupId);
        requireMember(userId, groupId);
        if (actorId.equals(userId)) {
            throw new BusinessRuleException("Use ownership transfer or group deletion instead of removing yourself");
        }
        memberRepository.deleteByGroupIdAndUserId(groupId, userId);
    }

    @Transactional
    public MemberResponse updateRole(Long actorId, Long groupId, Long userId, UpdateMemberRoleRequest request) {
        requireAdmin(actorId, groupId);
        GroupMember member = memberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new NotFoundException("Group member not found"));
        member.setRoleInGroup(request.role());
        return toMemberResponse(member);
    }

    public void requireMember(Long userId, Long groupId) {
        if (!memberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new AccessDeniedException("User is not a member of this group");
        }
    }

    public List<Long> groupIdsForUser(Long userId) {
        return memberRepository.findByUserId(userId).stream().map(GroupMember::getGroupId).toList();
    }

    private void requireAdmin(Long userId, Long groupId) {
        GroupMember member = memberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new AccessDeniedException("User is not a member of this group"));
        if (member.getRoleInGroup() == GroupRole.MEMBER) {
            throw new AccessDeniedException("Only owner or admin can manage group members");
        }
    }

    private GroupRole roleOrMember(GroupRole role) {
        return role == null ? GroupRole.MEMBER : role;
    }

    private FamilyGroup findGroup(Long groupId) {
        return groupRepository.findById(groupId).orElseThrow(() -> new NotFoundException("Group not found"));
    }

    private GroupResponse toResponse(FamilyGroup group) {
        List<MemberResponse> members = memberRepository.findByGroupId(group.getId()).stream()
                .map(this::toMemberResponse)
                .toList();
        return new GroupResponse(group.getId(), group.getName(), group.getOwnerId(), group.getCreatedAt(), members);
    }

    private MemberResponse toMemberResponse(GroupMember member) {
        return new MemberResponse(member.getId(), member.getGroupId(), member.getUserId(),
                member.getRoleInGroup(), member.getJoinedAt());
    }
}
