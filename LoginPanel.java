package eduplatform.presentation.ui;

import eduplatform.domain.entity.*;
import eduplatform.presentation.controller.AuthController;
import eduplatform.presentation.worker.BackgroundTask;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;
import static eduplatform.presentation.ui.Theme.*;
public final class LoginPanel extends JPanel {
    private final AuthController controller;
    private final Consumer<User> authenticated;
    private final JPanel form=vertical();
    private final JTextField login=field(new JTextField()),name=field(new JTextField());
    private final JPasswordField password=field(new JPasswordField());
    private Role selectedRole=Role.STUDENT;
    private final JLabel message=label(" ",13,Font.PLAIN,CORAL);
    private boolean registration=false,busy=false;
    public LoginPanel(AuthController controller,Consumer<User> authenticated){
        this.controller=controller;this.authenticated=authenticated;
        setLayout(new GridLayout(1,2,0,0));setBackground(WHITE);
        JPanel left=gradient(new Color(0x6550E7),new Color(0x9279F7),0);left.setLayout(new BorderLayout());pad(left,45,45,40,42);
        JPanel top=vertical();stack(top,label("EduPlatform",29,Font.BOLD,WHITE),30);
        JLabel big=label("<html>Твоё пространство<br>для обучения</html>",35,Font.BOLD,WHITE);stack(top,big,15);
        stack(top,wrap("Курсы, задания и учебные результаты — всё в одном месте.",300,18,new Color(0xF1EDFF)),12);left.add(top,BorderLayout.NORTH);
        Artwork art=new Artwork(PURPLE,0);art.setPreferredSize(new Dimension(300,240));left.add(art,BorderLayout.CENTER);
        JPanel bottom=vertical();stack(bottom,label("Smart технологии  •  24.250",14,Font.BOLD,WHITE),8);stack(bottom,label("Матмурат Наргиз  ·  Серикбаева Жанель",12,Font.PLAIN,new Color(0xEBE6FF)),0);left.add(bottom,BorderLayout.SOUTH);add(left);
        JPanel right=new JPanel(new GridBagLayout());right.setBackground(WHITE);pad(right,35,44,35,44);
        form.setPreferredSize(new Dimension(360,525));GridBagConstraints gbc=new GridBagConstraints();gbc.fill=GridBagConstraints.HORIZONTAL;gbc.weightx=1;right.add(form,gbc);JScrollPane holder=scroll(right);holder.getViewport().setBackground(WHITE);add(holder);login.addActionListener(e->password.requestFocusInWindow());password.addActionListener(e->submit());render();
    }
    private void render(){
        form.removeAll();form.setPreferredSize(new Dimension(370,registration?625:535));
        stack(form,title(registration?"Создать аккаунт":"С возвращением!",30),9);
        stack(form,muted(registration?"Заполните данные для регистрации":"Войдите в свой учебный кабинет"),27);
        if(registration){stack(form,title("Имя и фамилия",14),6);stack(form,name,14);}
        stack(form,title("Логин",14),6);stack(form,login,14);stack(form,title("Пароль",14),6);stack(form,password,8);
        JCheckBox reveal=new JCheckBox("Показать пароль");reveal.setOpaque(false);reveal.setForeground(MUTED);char echo=password.getEchoChar()==0?'•':password.getEchoChar();password.setEchoChar(echo);reveal.addActionListener(e->password.setEchoChar(reveal.isSelected()?(char)0:echo));stack(form,reveal,12);
        if(registration){stack(form,title("Роль",14),5);JPanel roles=new JPanel(new GridLayout(1,2,8,0));roles.setOpaque(false);for(Role r:Role.values()){JButton b=button(r.title(),selectedRole==r?PURPLE:LAVENDER,selectedRole==r?WHITE:VIOLET,()->{if(!busy){selectedRole=r;render();}});roles.add(b);}stack(form,roles,10);}
        JButton go=primary(registration?"Зарегистрироваться":"Войти в EduPlatform",this::submit);go.setMaximumSize(new Dimension(Integer.MAX_VALUE,48));go.setEnabled(!busy);stack(form,go,12);
        JButton swap=soft(registration?"Уже есть аккаунт? Войти":"Нет аккаунта? Зарегистрироваться",()->{if(!busy){registration=!registration;message.setText(" ");render();}});swap.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));swap.setEnabled(!busy);stack(form,swap,10);
        if(!registration){JPanel demo=horizontal(5);JButton s=button("Демо: студент",MINT,TEAL,()->fill("student"));JButton t=button("Демо: преподаватель",PEACH,CORAL,()->fill("teacher"));s.setEnabled(!busy);t.setEnabled(!busy);demo.add(s);demo.add(t);stack(form,demo,7);}
        stack(form,message,0);form.revalidate();form.repaint();
    }
    private void fill(String user){if(!busy){login.setText(user);password.setText("Edu2026!");message.setText("Демо-данные заполнены. Нажмите «Войти».");}}
    private void submit(){
        if(busy)return;busy=true;String l=login.getText(),n=name.getText();char[] p=password.getPassword();Role r=selectedRole;boolean reg=registration;message.setText("Выполняется вход…");render();
        new BackgroundTask<>(()->{try{return reg?controller.register(l,n,p,r):controller.login(l,p);}finally{Arrays.fill(p,'\0');}},u->{busy=false;password.setText("");authenticated.accept(u);},e->{busy=false;message.setText("<html>"+html(e.getMessage()==null?"Не удалось выполнить действие.":e.getMessage())+"</html>");render();}).execute();
    }
}
