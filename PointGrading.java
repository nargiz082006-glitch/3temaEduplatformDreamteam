package eduplatform.domain.strategy;

import eduplatform.domain.exception.EducationException;
public final class PointGrading implements GradingStrategy {
    public int validate(int points,int maximum)throws EducationException{
        if(points<0||points>maximum)throw new EducationException("Балл должен быть от 0 до "+maximum);
        return points;
    }
}
