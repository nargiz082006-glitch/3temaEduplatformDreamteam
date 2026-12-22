package eduplatform.domain.strategy;

import eduplatform.domain.exception.EducationException;
public interface GradingStrategy { int validate(int points,int maximum) throws EducationException; }
