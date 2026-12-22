package eduplatform.presentation.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
public final class Theme {
    public static final Color BG=new Color(0xF5F5FC),WHITE=Color.WHITE,INK=new Color(0x232344),MUTED=new Color(0x666982),PURPLE=new Color(0x6854E8),VIOLET=new Color(0x4935B8),TEAL=new Color(0x118B80),CORAL=new Color(0xD95D61),LINE=new Color(0xE6E5F1),LAVENDER=new Color(0xECE8FF),MINT=new Color(0xE0F7F1),PEACH=new Color(0xFFF0E8),NAVY=new Color(0x27244E);
    private Theme(){}
    public static void install(){
        UIManager.put("Label.font",font(14,Font.PLAIN));UIManager.put("Button.font",font(14,Font.BOLD));
        UIManager.put("TextField.font",font(15,Font.PLAIN));UIManager.put("PasswordField.font",font(15,Font.PLAIN));
        UIManager.put("ComboBox.font",font(14,Font.PLAIN));UIManager.put("TextArea.font",font(14,Font.PLAIN));
        UIManager.put("ScrollBar.width",10);UIManager.put("OptionPane.messageFont",font(14,Font.PLAIN));
        UIManager.put("Panel.background",BG);UIManager.put("Label.foreground",INK);
    }
    public static Font font(int size,int style){return new Font("SansSerif",style,size);}
    public static JLabel label(String value,int size,int weight,Color color){JLabel l=new JLabel(value);l.setFont(font(size,weight));l.setForeground(color);return l;}
    public static JLabel title(String t,int size){return label(t,size,Font.BOLD,INK);}
    public static JLabel muted(String t){return label(t,14,Font.PLAIN,MUTED);}
    public static JPanel vertical(){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    public static JPanel horizontal(int gap){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,gap,0));p.setOpaque(false);return p;}
    public static void stack(JPanel p,Component c,int gap){if(c instanceof JComponent jc){jc.setAlignmentX(Component.LEFT_ALIGNMENT);if(c instanceof JPanel || c instanceof JScrollPane)jc.setMaximumSize(new Dimension(Integer.MAX_VALUE,jc.getPreferredSize().height));}p.add(c);if(gap>0)p.add(Box.createVerticalStrut(gap));}
    public static void pad(JComponent p,int top,int left,int bottom,int right){p.setBorder(new EmptyBorder(top,left,bottom,right));}
    public static JPanel card(Color c,int radius){
        JPanel p=new JPanel(){protected void paintComponent(Graphics g){Graphics2D x=(Graphics2D)g.create();x.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);x.setColor(c);x.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);x.dispose();super.paintComponent(g);}};
        p.setOpaque(false);return p;
    }
    public static JButton button(String text,Color bg,Color fg,Runnable action){
        JButton b=new JButton(text){
            protected void paintComponent(Graphics g){Graphics2D x=(Graphics2D)g.create();x.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill=!isEnabled()?new Color(0xE3E3EB):getModel().isPressed()?bg.darker():getModel().isRollover()?mix(bg,Color.WHITE,.13):bg;
                x.setColor(fill);x.fillRoundRect(0,0,getWidth(),getHeight(),14,14);x.dispose();super.paintComponent(g);}
        };
        b.setForeground(fg);b.setFont(font(14,Font.BOLD));b.setBorder(new EmptyBorder(12,17,12,17));b.setContentAreaFilled(false);b.setFocusPainted(false);b.setOpaque(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->action.run());return b;
    }
    public static JButton primary(String text,Runnable action){return button(text,PURPLE,WHITE,action);}
    public static JButton soft(String text,Runnable action){return button(text,LAVENDER,VIOLET,action);}
    public static Color mix(Color a,Color b,double f){return new Color((int)(a.getRed()*(1-f)+b.getRed()*f),(int)(a.getGreen()*(1-f)+b.getGreen()*f),(int)(a.getBlue()*(1-f)+b.getBlue()*f));}
    public static <T extends JTextField> T field(T field){field.setFont(font(15,Font.PLAIN));field.setForeground(INK);field.setBackground(WHITE);field.setBorder(new CompoundBorder(new LineBorder(LINE,1,true),new EmptyBorder(11,12,11,12)));field.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));field.setPreferredSize(new Dimension(300,46));return field;}
    public static JTextArea area(String text,int rows){JTextArea a=new JTextArea(text,rows,26);a.setLineWrap(true);a.setWrapStyleWord(true);a.setBorder(new EmptyBorder(10,10,10,10));a.setForeground(INK);a.setBackground(WHITE);return a;}
    public static JScrollPane scroll(Component c){JScrollPane s=new JScrollPane(c);s.setBorder(null);s.getViewport().setOpaque(false);s.setOpaque(false);s.getVerticalScrollBar().setUnitIncrement(22);s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);return s;}
    public static JLabel badge(String text,Color bg,Color fg){JLabel l=label(text,12,Font.BOLD,fg);l.setOpaque(true);l.setBackground(bg);pad(l,6,9,6,9);return l;}
    public static String html(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>");}
    public static JLabel wrap(String s,int width,int size,Color c){return label("<html><div style='width:"+width+"px'>"+html(s)+"</div></html>",size,Font.PLAIN,c);}
    public static JPanel gradient(Color start,Color end,int radius){
        JPanel p=new JPanel(){protected void paintComponent(Graphics g){Graphics2D x=(Graphics2D)g.create();x.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);x.setPaint(new GradientPaint(0,0,start,getWidth(),getHeight(),end));x.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);x.dispose();super.paintComponent(g);}};
        p.setOpaque(false);return p;
    }
}
