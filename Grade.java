package eduplatform.domain.entity;

public record Grade(Integer points,int maxPoints,String feedback) {
    public boolean graded(){return points!=null;}
    public int percent(){return graded()?(int)Math.round(points*100.0/maxPoints):0;}
}
