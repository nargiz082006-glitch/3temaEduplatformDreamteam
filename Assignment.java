package eduplatform.domain.entity;

import java.time.LocalDate;
public record Assignment(long id,long courseId,String courseTitle,String title,String description,LocalDate deadline,int maxPoints,String status) {}
