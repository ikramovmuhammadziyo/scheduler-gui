package hot.coffee.scheduler.model;

import hot.coffee.scheduler.enums.Positions;

public class OtherStaff extends Staff{
    private Positions position;
    public Positions getPosition() { return position; }
    public void setPosition(Positions position) { this.position = position; }
    public String toString() { return "Teacher{" + "name='" + name + '\'' + ", age=" + age + ", position='" + position + '\'' + ", email='" + email + '\'' + '}'; }
}