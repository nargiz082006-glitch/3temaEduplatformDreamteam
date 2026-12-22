package eduplatform.domain.entity;

public record Course(long id,String title,String description,String category,long teacherId,String teacherName,boolean enrolled,int students,int tasks) {}
