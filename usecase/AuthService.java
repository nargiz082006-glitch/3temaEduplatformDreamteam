package eduplatform.application.usecase;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import eduplatform.domain.repository.AccountRepository;
import eduplatform.domain.security.PasswordHasher;
import java.util.Locale;
public final class AuthService {
    private final AccountRepository accounts;
    private final PasswordHasher passwords;
    public AuthService(AccountRepository accounts,PasswordHasher passwords){this.accounts=accounts;this.passwords=passwords;}
    private String login(String value){return value.strip().toLowerCase(Locale.ROOT);}
    public User signIn(String login,char[] password)throws EducationException {
        if(login.isBlank()||password.length==0)throw new EducationException("Укажите логин и пароль.");
        Account a=accounts.find(login(login)).orElseThrow(()->new EducationException("Неверный логин или пароль."));
        if(!passwords.matches(password,a.passwordHash()))throw new EducationException("Неверный логин или пароль.");
        return a.user();
    }
    public User register(String login,String name,char[] password,Role role)throws EducationException{
        String l=login(login);
        if(!l.matches("[a-z0-9._-]{3,30}"))throw new EducationException("Логин: 3–30 латинских букв, цифр, точек или дефисов.");
        if(name.strip().length()<2||name.length()>100)throw new EducationException("Укажите имя (2–100 символов).");
        if(password.length<8||password.length>128)throw new EducationException("Пароль должен содержать от 8 до 128 символов.");
        return accounts.create(l,name.strip(),passwords.hash(password),role);
    }
}
