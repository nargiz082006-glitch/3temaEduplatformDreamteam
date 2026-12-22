package eduplatform.domain.entity;

import java.time.LocalDateTime;
// A submission owns its grade value (composition).
public record Submission(long id,long assignmentId,String courseTitle,String assignmentTitle,String studentName,String answer,LocalDateTime submittedAt,Grade grade) {}
