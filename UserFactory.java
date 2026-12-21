package eduplatform.domain.factory;

import eduplatform.domain.entity.*;
public final class UserFactory {
    private UserFactory(){}
    public static User create(long id,String login,String name,Role role){
        return role==Role.TEACHER?new Teacher(id,login,name):new Student(id,login,name);
    }
}
