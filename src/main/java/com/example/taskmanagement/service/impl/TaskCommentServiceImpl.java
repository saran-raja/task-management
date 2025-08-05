package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.TaskComment;
import com.example.taskmanagement.repository.TaskCommentRepository;
import com.example.taskmanagement.service.TaskCommentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskCommentServiceImpl implements TaskCommentService {
    private final TaskCommentRepository commentRepository;

    @Override
    @Transactional
    public TaskComment addComment(TaskComment comment, String authorId) {
        comment.setId(null);
        comment.setAuthorId(UUID.fromString(authorId));
        comment.setCreatedAt(Instant.now());
        comment.setUpdatedAt(Instant.now());
        return commentRepository.save(comment);
    }

    @Override
    public List<TaskComment> listComments(UUID taskId) {
        return commentRepository.findByTaskId(taskId);
    }

    @Override
    public Optional<TaskComment> getComment(UUID id) {
        return commentRepository.findById(id);
    }

    @Override
    @Transactional
    public TaskComment updateComment(UUID id, String content, String authorId) {
        TaskComment comment = commentRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Comment not found"));
        if (!comment.getAuthorId().toString().equals(authorId))
            throw new SecurityException("Only the author can edit this comment");
        comment.setContent(content);
        comment.setUpdatedAt(Instant.now());
        return commentRepository.save(comment);
    }

    @Override
    @Transactional
    public void deleteComment(UUID id, String authorId) {
        TaskComment comment = commentRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Comment not found"));
        if (!comment.getAuthorId().toString().equals(authorId))
            throw new SecurityException("Only the author can delete this comment");
        commentRepository.deleteById(id);
    }
}
