package eduplatform.domain.entity;

public enum Role {
    STUDENT("Студент"), TEACHER("Преподаватель");
    private final String title;
    Role(String title){this.title=title;}
    public String title(){return title;}
    @Override public String toString(){return title;}
}
