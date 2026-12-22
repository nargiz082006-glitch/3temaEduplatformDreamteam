package eduplatform.domain.entity;

public final class Student extends User {
    public Student(long id,String login,String name){super(id,login,name);}
    @Override public Role role(){return Role.STUDENT;}
}
