package eduplatform.presentation.controller;

import eduplatform.application.usecase.AuthService;
import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
public final class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    public User login(String login,char[] password)throws EducationException{return auth.signIn(login,password);}
    public User register(String login,String name,char[] password,Role role)throws EducationException{return auth.register(login,name,password,role);}
}
