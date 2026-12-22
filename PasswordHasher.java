package eduplatform.domain.security;

import eduplatform.domain.exception.EducationException;
public interface PasswordHasher {
    String hash(char[] password) throws EducationException;
    boolean matches(char[] password,String hash) throws EducationException;
}
