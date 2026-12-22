package eduplatform.domain.repository;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import java.util.List;
public interface CourseRepository {
    List<Course> courses(User user) throws EducationException;
    void createCourse(User teacher,String title,String description,String category) throws EducationException;
    void updateCourse(User teacher,long id,String title,String description,String category) throws EducationException;
    void deleteCourse(User teacher,long id) throws EducationException;
    void enroll(User student,long id) throws EducationException;
}
