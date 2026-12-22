package eduplatform.domain.repository;

import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import java.util.Optional;
public interface AccountRepository {
    Optional<Account> find(String login) throws EducationException;
    User create(String login,String name,String hash,Role role) throws EducationException;
}
