package eduplatform.domain.entity;

public abstract class User {
    private final long id;
    private final String login, name;
    protected User(long id,String login,String name){this.id=id;this.login=login;this.name=name;}
    public long id(){return id;}
    public String login(){return login;}
    public String name(){return name;}
    public abstract Role role();
    public boolean isTeacher(){return role()==Role.TEACHER;}
}
