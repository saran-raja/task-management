package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.TaskComment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskCommentService {
    TaskComment addComment(TaskComment comment, String authorId);
    List<TaskComment> listComments(UUID taskId);
    Optional<TaskComment> getComment(UUID id);
    TaskComment updateComment(UUID id, String content, String authorId);
    void deleteComment(UUID id, String authorId);
}
