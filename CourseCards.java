package eduplatform.presentation.ui;

import eduplatform.domain.entity.Course;
import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.function.Consumer;
import static eduplatform.presentation.ui.Theme.*;
public final class CourseCards {
    private CourseCards(){}
    private static final Color[] COLORS={PURPLE,new Color(0x14978D),new Color(0xDF8151),new Color(0x5275D8)};
    public static JPanel grid(List<Course> courses,boolean teacher,Consumer<Course> open,Consumer<Course> edit,Consumer<Course> remove,Consumer<Course> enroll){
        JPanel result=new JPanel(new GridLayout(0,2,16,16));result.setOpaque(false);result.setAlignmentX(Component.LEFT_ALIGNMENT);
        if(courses.isEmpty()){JPanel empty=card(WHITE,20);pad(empty,24,24,24,24);empty.add(muted("Пока нет курсов."));result.add(empty);return result;}
        for(Course c:courses){int i=(int)Math.floorMod(c.id(),COLORS.length);Color accent=COLORS[i];
            JPanel card=card(WHITE,23);card.setLayout(new BorderLayout(0,0));pad(card,10,10,12,10);
            JPanel cover=gradient(accent,mix(accent,WHITE,.20),16);cover.setLayout(new BorderLayout());pad(cover,12,13,8,10);cover.setPreferredSize(new Dimension(290,112));
            JPanel tag=vertical();stack(tag,label(c.category(),13,Font.BOLD,WHITE),6);stack(tag,label(c.tasks()+" заданий",12,Font.PLAIN,WHITE),0);cover.add(tag,BorderLayout.WEST);
            Artwork art=new Artwork(accent,i);art.setPreferredSize(new Dimension(140,95));cover.add(art,BorderLayout.EAST);card.add(cover,BorderLayout.NORTH);
            JPanel body=vertical();pad(body,15,8,0,8);stack(body,label("<html><div style='width:238px'>"+html(c.title())+"</div></html>",19,Font.BOLD,INK),8);
            String desc=c.description().length()>100?c.description().substring(0,97)+"…":c.description();stack(body,wrap(desc,230,13,MUTED),10);
            stack(body,muted(c.teacherName()+"  ·  "+c.students()+" студ."),12);
            JPanel actions=horizontal(5);actions.add(soft("Открыть",()->open.accept(c)));
            if(teacher){actions.add(soft("Изменить",()->edit.accept(c)));actions.add(button("Удалить",PEACH,CORAL,()->remove.accept(c)));}
            else if(!c.enrolled())actions.add(primary("Записаться",()->enroll.accept(c)));else actions.add(badge("Вы записаны",MINT,TEAL));
            stack(body,actions,0);card.add(body,BorderLayout.CENTER);result.add(card);
        }return result;
    }
}
