package eduplatform.domain.repository;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import java.util.List;
public interface SubmissionRepository {
    List<Submission> submissions(User user) throws EducationException;
    void submit(User student,long assignment,String text) throws EducationException;
    void grade(User teacher,long submission,int points,String feedback) throws EducationException;
}
