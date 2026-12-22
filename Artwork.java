package eduplatform.presentation.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
public final class Artwork extends JComponent {
    private final Color accent;
    private final int variant;
    public Artwork(Color accent,int variant){this.accent=accent;this.variant=variant;setOpaque(false);}
    @Override protected void paintComponent(Graphics g){
        Graphics2D x=(Graphics2D)g.create();x.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        double scale=Math.min(getWidth()/300.0,getHeight()/190.0);
        x.translate((getWidth()-300*scale)/2,(getHeight()-190*scale)/2);x.scale(scale,scale);
        x.setColor(new Color(255,255,255,35));x.fill(new Ellipse2D.Double(32,2,230,188));x.setColor(new Color(255,255,255,30));x.fill(new Ellipse2D.Double(210,6,76,76));
        x.setColor(new Color(255,255,255,170));x.setStroke(new BasicStroke(2.5f));spark(x,25,54);spark(x,269,133);spark(x,235,22);
        if(variant%3==0){
            x.rotate(-.10,150,103);x.setColor(new Color(0x211D57));x.fillRoundRect(70,46,165,118,19,19);
            x.setColor(Color.WHITE);x.fillRoundRect(61,36,165,118,19,19);
            x.setColor(new Color(0xE8E4FF));x.fillRoundRect(74,50,139,25,10,10);
            x.setColor(accent);x.fillRoundRect(76,87,51,50,12,12);
            x.setColor(new Color(0xC7C5E4));for(int i=0;i<3;i++)x.fillRoundRect(138,89+i*15,63-i*10,7,6,6);
            x.setColor(new Color(0xFFC669));x.fillOval(190,118,44,44);x.setStroke(new BasicStroke(4));x.setColor(new Color(0x70481D));x.drawLine(201,139,207,145);x.drawLine(207,145,219,132);
        }else if(variant%3==1){
            x.setColor(new Color(0x221F50));x.fillRoundRect(77,62,158,97,13,13);x.setColor(Color.WHITE);x.fillRoundRect(67,49,158,97,13,13);
            x.setColor(accent);x.fillRoundRect(83,63,126,65,8,8);x.setColor(Color.WHITE);x.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));x.drawPolyline(new int[]{125,109,125},new int[]{82,96,110},3);x.drawPolyline(new int[]{168,184,168},new int[]{82,96,110},3);x.drawLine(155,78,139,115);
        }else{
            x.setColor(new Color(0x24224D));x.fillRoundRect(73,45,150,117,18,18);x.setColor(Color.WHITE);x.fillRoundRect(64,35,150,117,18,18);
            x.setColor(accent);for(int i=0;i<4;i++)x.fillRoundRect(84+i*28,124-i*18,17,18+i*18,7,7);
            x.setColor(new Color(0xFFC669));x.fillOval(177,17,51,51);x.setColor(new Color(0x604120));x.setStroke(new BasicStroke(3));x.drawLine(202,29,202,43);x.drawLine(202,43,212,43);
        }x.dispose();
    }
    private void spark(Graphics2D x,int a,int b){x.drawLine(a-7,b,a+7,b);x.drawLine(a,b-7,a,b+7);}
}
