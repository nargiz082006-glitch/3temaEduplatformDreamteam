package eduplatform.presentation.ui;

import eduplatform.application.dto.Overview;
import eduplatform.domain.entity.*;
import eduplatform.domain.exception.EducationException;
import eduplatform.presentation.controller.LearningController;
import eduplatform.presentation.worker.BackgroundTask;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import static eduplatform.presentation.ui.Theme.*;
public final class DashboardPanel extends JPanel {
    private final LearningController controller;
    private final User user;
    private final Runnable logout;
    private final JPanel nav=vertical(),body=vertical();
    private final JLabel pageTitle=title("Обзор",22),notice=muted(""),identity=title("",14);
    private final JScrollPane bodyScroll=scroll(body);
    private final Runnable listener;
    private Overview data=new Overview(List.of(),List.of(),List.of());
    private String page="Обзор",keyword="";
    private boolean busy=false,dirty=false,closed=false;
    private Long courseFilter=null;
    public DashboardPanel(LearningController controller,Runnable logout){
        this.controller=controller;this.user=controller.user();this.logout=logout;
        setLayout(new BorderLayout());setBackground(BG);
        JPanel side=new JPanel(new BorderLayout());side.setBackground(NAVY);side.setPreferredSize(new Dimension(224,600));pad(side,26,18,21,18);
        JPanel logo=vertical();stack(logo,label("EduPlatform",24,Font.BOLD,WHITE),8);stack(logo,label("Учебное пространство",12,Font.PLAIN,new Color(0xCAC6F0)),34);side.add(logo,BorderLayout.NORTH);
        side.add(nav,BorderLayout.CENTER);
        JPanel profile=vertical();stack(profile,label("<html><div style='width:172px'>"+html(user.name())+"</div></html>",14,Font.BOLD,WHITE),5);stack(profile,label(user.role().title(),13,Font.PLAIN,new Color(0xC1BCEC)),17);
        JButton exit=button("Выйти из аккаунта",new Color(0x45416F),WHITE,()->{if(!busy){close();logout.run();}});exit.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));stack(profile,exit,0);side.add(profile,BorderLayout.SOUTH);add(side,BorderLayout.WEST);
        JPanel right=new JPanel(new BorderLayout());right.setBackground(BG);
        JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);pad(header,18,26,8,26);header.add(pageTitle,BorderLayout.WEST);
        JPanel controls=horizontal(10);identity.setText(user.role().title());controls.add(badge(user.role().title(),LAVENDER,VIOLET));controls.add(soft("Обновить",this::refresh));header.add(controls,BorderLayout.EAST);right.add(header,BorderLayout.NORTH);
        pad(body,12,26,24,26);bodyScroll.setBorder(null);right.add(bodyScroll,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);pad(footer,7,26,12,26);footer.add(notice,BorderLayout.CENTER);right.add(footer,BorderLayout.SOUTH);add(right,BorderLayout.CENTER);
        listener=()->SwingUtilities.invokeLater(()->{if(!closed){dirty=true;if(!busy)refresh();}});
        controller.watch(listener);render();
    }
    public void close(){closed=true;controller.unwatch(listener);}
    public void start(){refresh();}
    // Used for deterministic visual previews (no database access).
    public void displaySnapshot(Overview sample){this.data=sample;render();}
    private void navigate(String next){if(busy)return;page=next;keyword="";courseFilter=null;render();bodyScroll.getVerticalScrollBar().setValue(0);}
    private void nav(){
        nav.removeAll();String[] names={"Обзор","Курсы","Задания","Работы и оценки","Уведомления","Профиль"};
        String[] icons={"◈","▤","☷","✓","●","◎"};
        for(int i=0;i<names.length;i++){String n=names[i];boolean active=n.equals(page);
            JButton b=button(icons[i]+"    "+n,active?PURPLE:NAVY,active?WHITE:new Color(0xDDD9F6),()->navigate(n));b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));stack(nav,b,8);}
        nav.revalidate();nav.repaint();
    }
    public void refresh(){
        if(busy||closed)return;busy=true;dirty=false;status("Загрузка учебных данных…",MUTED);
        new BackgroundTask<>(controller::load,d->{if(closed)return;busy=false;data=d;render();status("Данные обновлены",TEAL);if(dirty)refresh();},e->{if(closed)return;busy=false;error(e);}).execute();
    }
    @FunctionalInterface private interface Job{void execute()throws EducationException;}
    private void change(Job job){if(busy||closed)return;busy=true;status("Сохраняем изменения…",MUTED);
        new BackgroundTask<>(()->{job.execute();return true;},ok->{if(closed)return;busy=false;status("Изменения сохранены",TEAL);refresh();},e->{if(closed)return;busy=false;error(e);}).execute();}
    private void status(String s,Color c){notice.setText(s);notice.setForeground(c);}
    private void error(Throwable e){status(e.getMessage()==null?"Не удалось выполнить действие.":e.getMessage(),CORAL);}
    private void render(){
        nav();pageTitle.setText(page);body.removeAll();
        switch(page){case "Курсы"->coursePage();case "Задания"->assignmentPage();case "Работы и оценки"->submissionPage();case "Уведомления"->notificationPage();case "Профиль"->profilePage();default->overviewPage();}
        body.add(Box.createVerticalGlue());body.revalidate();body.repaint();
    }
    private void heading(String titleText,String subtitle,Runnable action,String buttonText){
        JPanel row=new JPanel(new BorderLayout(10,0));row.setOpaque(false);JPanel words=vertical();stack(words,title(titleText,26),5);stack(words,muted(subtitle),0);row.add(words,BorderLayout.CENTER);
        if(action!=null)row.add(primary(buttonText,action),BorderLayout.EAST);stack(body,row,18);
    }
    private void overviewPage(){
        JPanel hero=gradient(new Color(0x6651E8),new Color(0x9880F9),24);hero.setLayout(new BorderLayout(8,0));pad(hero,23,25,23,20);
        JPanel left=vertical();stack(left,label(user.isTeacher()?"Кабинет преподавателя":"Кабинет студента",13,Font.BOLD,new Color(0xF2EEFF)),10);
        String first=user.name().split(" ")[0];stack(left,label("<html>Привет, "+html(first)+"!</html>",32,Font.BOLD,WHITE),10);
        stack(left,wrap(user.isTeacher()?"Создавайте курсы, публикуйте задания и отслеживайте прогресс студентов.":"Продолжай учиться, выполняй задания и следи за результатами.",335,15,WHITE),17);
        stack(left,button(user.isTeacher()?"Создать курс":"Найти курс",WHITE,VIOLET,user.isTeacher()?()->courseForm(null):()->navigate("Курсы")),0);
        hero.add(left,BorderLayout.CENTER);Artwork art=new Artwork(PURPLE,0);art.setPreferredSize(new Dimension(225,165));hero.add(art,BorderLayout.EAST);stack(body,hero,18);
        long courses=user.isTeacher()?data.courses().size():data.courses().stream().filter(Course::enrolled).count();
        long pending=user.isTeacher()?data.submissions().stream().filter(s->!s.grade().graded()).count():data.assignments().stream().filter(a->a.status().equals("К выполнению")).count();
        long graded=data.submissions().stream().filter(s->s.grade().graded()).count();
        JPanel metrics=new JPanel(new GridLayout(1,3,13,0));metrics.setOpaque(false);metrics.add(metric("Курсы",Long.toString(courses),LAVENDER,VIOLET));metrics.add(metric(user.isTeacher()?"На проверке":"К выполнению",Long.toString(pending),PEACH,CORAL));metrics.add(metric("Оценено",Long.toString(graded),MINT,TEAL));stack(body,metrics,24);
        heading(user.isTeacher()?"Ваши курсы":"Курсы для обучения",user.isTeacher()?"Управляйте образовательными материалами":"Выберите курс, чтобы посмотреть задания",()->navigate("Курсы"),"Все курсы");
        List<Course> visible=user.isTeacher()?data.courses():data.courses().stream().filter(Course::enrolled).toList();
        if(visible.isEmpty())visible=data.courses();stack(body,Courses(visible.stream().limit(4).toList()),0);
    }
    private JPanel metric(String name,String value,Color bg,Color color){
        JPanel p=card(bg,19);p.setLayout(new BorderLayout());pad(p,19,18,18,18);JPanel v=vertical();stack(v,label(name,13,Font.BOLD,color),10);stack(v,label(value,30,Font.BOLD,INK),0);p.add(v);return p;
    }
    private JPanel Courses(List<Course> rows){return CourseCards.grid(rows,user.isTeacher(),c->{if(!user.isTeacher()&&!c.enrolled()){FormDialog.info(this,c.title(),c.description()+"\n\nЗапишитесь на курс, чтобы получить доступ к заданиям.");return;}page="Задания";courseFilter=c.id();render();bodyScroll.getVerticalScrollBar().setValue(0);},this::courseForm,this::deleteCourse,c->change(()->controller.enroll(c.id())));}
    private void coursePage(){
        heading(user.isTeacher()?"Мои курсы":"Каталог курсов",user.isTeacher()?"Добавляйте и редактируйте курсы":"Найдите интересное направление",user.isTeacher()?()->courseForm(null):null,"+ Новый курс");
        JTextField search=field(new JTextField(keyword));JPanel row=new JPanel(new BorderLayout(8,0));row.setOpaque(false);row.add(search,BorderLayout.CENTER);row.add(soft("Найти",()->{keyword=search.getText();render();}),BorderLayout.EAST);search.addActionListener(e->{keyword=search.getText();render();});stack(body,row,17);
        stack(body,Courses(controller.search(data.courses(),keyword)),0);
    }
    private void courseForm(Course c){
        if(busy)return;LinkedHashMap<String,String> f=new LinkedHashMap<>();f.put("Название",c==null?"":c.title());f.put("Категория",c==null?"Программирование":c.category());f.put("Описание",c==null?"":c.description());
        var values=FormDialog.show(this,c==null?"Новый курс":"Редактирование курса","",f,Set.of("Описание"));if(values==null)return;
        change(()->{if(c==null)controller.createCourse(values.get("Название"),values.get("Описание"),values.get("Категория"));else controller.updateCourse(c.id(),values.get("Название"),values.get("Описание"),values.get("Категория"));});
    }
    private void deleteCourse(Course c){if(!busy&&FormDialog.confirm(this,"Удалить курс?","Курс «"+c.title()+"», задания и ответы будут удалены. Это действие необратимо."))change(()->controller.deleteCourse(c.id()));}
    private void assignmentPage(){
        String subtitle=courseFilter==null?"Сроки, задания и статус выполнения":data.courses().stream().filter(c->c.id()==courseFilter).findFirst().map(Course::title).orElse("Задания курса");
        heading("Задания",subtitle,user.isTeacher()?()->assignmentForm(null):null,"+ Добавить задание");
        if(courseFilter!=null)stack(body,soft("Показать все задания",()->{courseFilter=null;render();}),12);
        List<Assignment> rows=data.assignments().stream().filter(a->courseFilter==null||a.courseId()==courseFilter).toList();
        Object[][] values=rows.stream().map(a->new Object[]{a.title(),a.courseTitle(),a.deadline().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),a.maxPoints(),a.status()}).toArray(Object[][]::new);
        JTable t=Tables.create(new String[]{"Задание","Курс","Срок","Макс. балл","Статус"},values);t.getColumnModel().getColumn(0).setPreferredWidth(220);t.getColumnModel().getColumn(2).setPreferredWidth(90);
        stack(body,Tables.panel(t,rows.size()),16);
        JPanel actions=horizontal(8);actions.add(soft("Открыть задание",()->selected(t,rows,a->FormDialog.info(this,a.title(),a.description()+"\n\nСрок: "+a.deadline()+"\nМаксимум: "+a.maxPoints()+" баллов"))));
        if(user.isTeacher()){actions.add(soft("Изменить",()->selected(t,rows,this::assignmentForm)));actions.add(button("Удалить",PEACH,CORAL,()->selected(t,rows,a->{if(!busy&&FormDialog.confirm(this,"Удалить задание?","Все связанные ответы будут удалены."))change(()->controller.deleteAssignment(a.id()));})));}
        else actions.add(primary("Отправить ответ",()->selected(t,rows,this::submitForm)));stack(body,actions,14);
        if(rows.isEmpty())stack(body,muted("Здесь появятся задания доступных курсов."),0);
    }
    private <T> void selected(JTable t,List<T> rows,Consumer<T> action){if(busy)return;int i=Tables.selected(t);if(i<0){status("Сначала выберите строку.",CORAL);return;}action.accept(rows.get(i));}
    private void assignmentForm(Assignment a){
        if(busy)return;
        Course selection=null;if(a==null){
            if(data.courses().isEmpty()){status("Сначала создайте курс.",CORAL);return;}
            if(courseFilter!=null)selection=data.courses().stream().filter(c->c.id()==courseFilter).findFirst().orElse(null);
            if(selection==null){selection=chooseCourse();if(selection==null)return;}
        }
        long id=a==null?selection.id():a.id();LinkedHashMap<String,String> f=new LinkedHashMap<>();
        f.put("Название",a==null?"":a.title());f.put("Описание",a==null?"":a.description());f.put("Срок (ГГГГ-ММ-ДД)",a==null?LocalDate.now().plusDays(7).toString():a.deadline().toString());f.put("Максимум баллов",a==null?"100":Integer.toString(a.maxPoints()));
        var v=FormDialog.show(this,a==null?"Новое задание":"Редактирование задания",a==null?selection.title():a.courseTitle(),f,Set.of("Описание"));if(v==null)return;
        try{LocalDate due=LocalDate.parse(v.get("Срок (ГГГГ-ММ-ДД)"));int max=Integer.parseInt(v.get("Максимум баллов"));change(()->{if(a==null)controller.createAssignment(id,v.get("Название"),v.get("Описание"),due,max);else controller.updateAssignment(id,v.get("Название"),v.get("Описание"),due,max);});}catch(RuntimeException e){status("Проверьте дату и максимальный балл.",CORAL);}
    }
    private Course chooseCourse(){
        JDialog d=new JDialog(SwingUtilities.getWindowAncestor(this),"Выберите курс",Dialog.ModalityType.APPLICATION_MODAL);JPanel root=vertical();root.setOpaque(true);root.setBackground(WHITE);pad(root,24,24,24,24);stack(root,title("Выберите курс",23),15);
        JComboBox<String> combo=new JComboBox<>(data.courses().stream().map(Course::title).toArray(String[]::new));combo.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));stack(root,combo,20);Course[] selected={null};stack(root,primary("Продолжить",()->{selected[0]=data.courses().get(combo.getSelectedIndex());d.dispose();}),0);d.setContentPane(root);d.setSize(420,220);d.setLocationRelativeTo(this);d.setVisible(true);return selected[0];
    }
    private void submitForm(Assignment a){LinkedHashMap<String,String> f=new LinkedHashMap<>();String previous=data.submissions().stream().filter(s->s.assignmentId()==a.id()).map(Submission::answer).findFirst().orElse("");f.put("Ваш ответ",previous);
        var v=FormDialog.show(this,"Отправить работу",a.title()+" • "+a.description()+(previous.isEmpty()?"":" • Повторная отправка сбросит прежнюю оценку."),f,Set.of("Ваш ответ"));if(v!=null)change(()->controller.submit(a.id(),v.get("Ваш ответ")));}
    private void submissionPage(){
        heading(user.isTeacher()?"Работы студентов":"Мои результаты",user.isTeacher()?"Проверяйте ответы и выставляйте оценки":"Баллы, обратная связь и прогресс",null,"");
        if(!user.isTeacher()&&!data.submissions().isEmpty()){
            Map<String,Integer> av=controller.averages(data.submissions());if(!av.isEmpty()){JPanel stats=new JPanel(new GridLayout(0,2,12,12));stats.setOpaque(false);av.forEach((name,val)->stats.add(metric(name,val+"%",MINT,TEAL)));stack(body,stats,17);}}
        List<Submission> rows=data.submissions();
        Object[][] values=rows.stream().map(s->new Object[]{s.assignmentTitle(),s.courseTitle(),user.isTeacher()?s.studentName():s.submittedAt().toLocalDate().toString(),s.grade().graded()?s.grade().points()+" / "+s.grade().maxPoints():"На проверке",s.grade().feedback().isBlank()?"—":s.grade().feedback()}).toArray(Object[][]::new);
        JTable t=Tables.create(new String[]{"Задание","Курс",user.isTeacher()?"Студент":"Отправлено","Оценка","Комментарий"},values);stack(body,Tables.panel(t,rows.size()),16);
        JPanel actions=horizontal(8);actions.add(soft("Посмотреть ответ",()->selected(t,rows,s->FormDialog.info(this,s.assignmentTitle(),s.answer()+"\n\nКомментарий: "+s.grade().feedback()))));
        if(user.isTeacher())actions.add(primary("Выставить оценку",()->selected(t,rows,this::gradeForm)));stack(body,actions,0);
    }
    private void gradeForm(Submission s){LinkedHashMap<String,String> f=new LinkedHashMap<>();f.put("Балл (макс. "+s.grade().maxPoints()+")",s.grade().graded()?s.grade().points().toString():"");f.put("Комментарий",s.grade().feedback());var v=FormDialog.show(this,"Оценить работу",s.studentName()+" — "+s.assignmentTitle(),f,Set.of("Комментарий"));if(v==null)return;try{int points=Integer.parseInt(v.values().iterator().next());change(()->controller.grade(s,points,v.get("Комментарий")));}catch(NumberFormatException e){status("Введите целое число.",CORAL);}}
    private void notificationPage(){
        heading("Уведомления","Актуальные задания и результаты",null,"");
        boolean any=false;
        for(Submission s:data.submissions()){
            if(user.isTeacher()&&!s.grade().graded()){stack(body,event("Новая работа",s.studentName()+" отправил(а): "+s.assignmentTitle(),PEACH,CORAL),10);any=true;}
            if(!user.isTeacher()&&s.grade().graded()){stack(body,event("Получена оценка",s.assignmentTitle()+" — "+s.grade().points()+" / "+s.grade().maxPoints(),MINT,TEAL),10);any=true;}
        }
        if(!user.isTeacher())for(Assignment a:data.assignments())if(a.status().equals("К выполнению")){stack(body,event("Задание к выполнению",a.title()+" • до "+a.deadline(),LAVENDER,VIOLET),10);any=true;}
        if(!any)stack(body,event("Пока нет новых событий","Они появятся после добавления заданий или работ.",LAVENDER,VIOLET),0);
    }
    private JPanel event(String titleText,String desc,Color bg,Color fg){JPanel p=card(WHITE,18);p.setLayout(new BorderLayout(12,0));pad(p,17,18,17,18);p.add(badge("●",bg,fg),BorderLayout.WEST);JPanel words=vertical();stack(words,title(titleText,16),5);stack(words,muted(desc),0);p.add(words);return p;}
    private void profilePage(){heading("Личный кабинет","Информация об аккаунте",null,"");JPanel p=card(WHITE,24);p.setLayout(new BorderLayout());pad(p,25,25,25,25);JPanel details=vertical();stack(details,badge(user.role().title(),LAVENDER,VIOLET),15);stack(details,title(user.name(),26),12);stack(details,muted("Логин: "+user.login()),10);stack(details,muted(user.isTeacher()?"Управление курсами и оценками":"Обучение и отслеживание результатов"),18);stack(details,soft("Выйти",()->{if(!busy){close();logout.run();}}),0);p.add(details);stack(body,p,0);}
}
