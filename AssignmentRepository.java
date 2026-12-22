package eduplatform.domain.repository;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import java.util.List;
import java.time.LocalDate;
public interface AssignmentRepository {
    List<Assignment> assignments(User user) throws EducationException;
    void createAssignment(User teacher,long course,String title,String description,LocalDate due,int max) throws EducationException;
    void updateAssignment(User teacher,long id,String title,String description,LocalDate due,int max) throws EducationException;
    void deleteAssignment(User teacher,long id) throws EducationException;
}
