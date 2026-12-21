package eduplatform.presentation.controller;

import eduplatform.application.usecase.LearningService;
import eduplatform.application.dto.Overview;
import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import java.util.*;
import java.time.LocalDate;
public final class LearningController {
    private final LearningService service;
    private final User user;
    public LearningController(LearningService service,User user){this.service=service;this.user=user;}
    public User user(){return user;}
    public Overview load()throws EducationException{return service.overview(user);}
    public void watch(Runnable r){service.subscribe(r);}
    public void unwatch(Runnable r){service.unsubscribe(r);}
    public List<Course> search(List<Course> c,String q){return service.search(c,q);}
    public Map<String,Integer> averages(List<Submission> s){return service.courseAverages(s);}
    public void createCourse(String t,String d,String c)throws EducationException{service.createCourse(user,t,d,c);}
    public void updateCourse(long id,String t,String d,String c)throws EducationException{service.updateCourse(user,id,t,d,c);}
    public void deleteCourse(long id)throws EducationException{service.deleteCourse(user,id);}
    public void enroll(long id)throws EducationException{service.enroll(user,id);}
    public void createAssignment(long id,String t,String d,LocalDate due,int max)throws EducationException{service.createAssignment(user,id,t,d,due,max);}
    public void updateAssignment(long id,String t,String d,LocalDate due,int max)throws EducationException{service.updateAssignment(user,id,t,d,due,max);}
    public void deleteAssignment(long id)throws EducationException{service.deleteAssignment(user,id);}
    public void submit(long id,String text)throws EducationException{service.submit(user,id,text);}
    public void grade(Submission s,int points,String feedback)throws EducationException{service.grade(user,s,points,feedback);}
}
