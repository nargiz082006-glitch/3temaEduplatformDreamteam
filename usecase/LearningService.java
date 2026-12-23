package eduplatform.application.usecase;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import eduplatform.domain.repository.*;
import eduplatform.domain.strategy.GradingStrategy;
import eduplatform.application.dto.Overview;
import eduplatform.application.observer.ChangePublisher;
import java.util.*;
import java.time.LocalDate;
public final class LearningService {
    private final CourseRepository courses;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final GradingStrategy grading;
    private final ChangePublisher changes=new ChangePublisher();
    public LearningService(CourseRepository c,AssignmentRepository a,SubmissionRepository s,GradingStrategy g){courses=c;assignments=a;submissions=s;grading=g;}
    public void subscribe(Runnable listener){changes.subscribe(listener);}
    public void unsubscribe(Runnable listener){changes.unsubscribe(listener);}
    public Overview overview(User user)throws EducationException{return new Overview(courses.courses(user),assignments.assignments(user),submissions.submissions(user));}
    private void require(User u,Role role)throws EducationException{if(u.role()!=role)throw new EducationException("У вас нет прав на это действие.");}
    private String text(String value,int max)throws EducationException{if(value==null||value.isBlank()||value.length()>max)throw new EducationException("Заполните поле (до "+max+" символов).");return value.strip();}
    private void limit(int n)throws EducationException{if(n<1||n>100)throw new EducationException("Максимальный балл: от 1 до 100.");}
    public void createCourse(User u,String t,String d,String c)throws EducationException{require(u,Role.TEACHER);courses.createCourse(u,text(t,100),text(d,2000),text(c,50));changes.publish();}
    public void updateCourse(User u,long id,String t,String d,String c)throws EducationException{require(u,Role.TEACHER);courses.updateCourse(u,id,text(t,100),text(d,2000),text(c,50));changes.publish();}
    public void deleteCourse(User u,long id)throws EducationException{require(u,Role.TEACHER);courses.deleteCourse(u,id);changes.publish();}
    public void enroll(User u,long id)throws EducationException{require(u,Role.STUDENT);courses.enroll(u,id);changes.publish();}
    public void createAssignment(User u,long course,String t,String d,LocalDate due,int max)throws EducationException{require(u,Role.TEACHER);limit(max);assignments.createAssignment(u,course,text(t,100),text(d,4000),due,max);changes.publish();}
    public void updateAssignment(User u,long id,String t,String d,LocalDate due,int max)throws EducationException{require(u,Role.TEACHER);limit(max);assignments.updateAssignment(u,id,text(t,100),text(d,4000),due,max);changes.publish();}
    public void deleteAssignment(User u,long id)throws EducationException{require(u,Role.TEACHER);assignments.deleteAssignment(u,id);changes.publish();}
    public void submit(User u,long id,String answer)throws EducationException{require(u,Role.STUDENT);submissions.submit(u,id,text(answer,10000));changes.publish();}
    public void grade(User u,Submission s,int points,String feedback)throws EducationException{
        require(u,Role.TEACHER);if(feedback.length()>2000)throw new EducationException("Комментарий — до 2000 символов.");
        submissions.grade(u,s.id(),grading.validate(points,s.grade().maxPoints()),feedback.strip());changes.publish();
    }
    // Iterator and Map: remove non-matching course cards, aggregate scores by course.
    public List<Course> search(List<Course> original,String keyword){
        List<Course> result=new ArrayList<>(original);String q=keyword.strip().toLowerCase(Locale.ROOT);
        Iterator<Course> it=result.iterator();while(it.hasNext()){Course c=it.next();if(!(c.title()+" "+c.category()+" "+c.teacherName()).toLowerCase(Locale.ROOT).contains(q))it.remove();}
        return result;
    }
    public Map<String,Integer> courseAverages(List<Submission> rows){
        Map<String,List<Integer>> groups=new LinkedHashMap<>();
        for(Submission row:rows)if(row.grade().graded())groups.computeIfAbsent(row.courseTitle(),k->new ArrayList<>()).add(row.grade().percent());
        Map<String,Integer> out=new LinkedHashMap<>();
        groups.forEach((k,v)->out.put(k,(int)Math.round(v.stream().mapToInt(Integer::intValue).average().orElse(0))));
        return out;
    }
}
