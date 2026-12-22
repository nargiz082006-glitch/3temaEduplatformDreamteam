package eduplatform.domain.entity;

public final class Teacher extends User {
    public Teacher(long id,String login,String name){super(id,login,name);}
    @Override public Role role(){return Role.TEACHER;}
}
