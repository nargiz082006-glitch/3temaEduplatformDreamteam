package eduplatform.application.dto;

import eduplatform.domain.entity.*;
import java.util.List;
public record Overview(List<Course> courses,List<Assignment> assignments,List<Submission> submissions) {
    public Overview {courses=List.copyOf(courses);assignments=List.copyOf(assignments);submissions=List.copyOf(submissions);}
}
