package com.aicontext.app.project;

import com.aicontext.app.common.exception.ResourceNotFoundException;
import com.aicontext.app.project.dto.CreateProjectRequest;
import com.aicontext.app.project.dto.ProjectResponse;
import com.aicontext.app.storage.domain.Project;
import com.aicontext.app.storage.domain.User;
import com.aicontext.app.storage.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse create(User user, CreateProjectRequest request) {
        return ProjectResponse.from(projectRepository.save(Project.builder()
                .user(user).name(request.name()).description(request.description())
                .platform(request.platform()).build()));
    }

    public List<ProjectResponse> listForUser(UUID userId) {
        return projectRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream().map(ProjectResponse::from).toList();
    }

    public ProjectResponse get(UUID userId, UUID projectId) {
        return projectRepository.findByIdAndUserId(projectId, userId)
                .map(ProjectResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    @Transactional
    public ProjectResponse update(UUID userId, UUID projectId, CreateProjectRequest request) {
        Project project = projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        project.setName(request.name());
        project.setDescription(request.description());
        project.setPlatform(request.platform());
        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public void delete(UUID userId, UUID projectId) {
        Project project = projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        projectRepository.delete(project);
    }
}
