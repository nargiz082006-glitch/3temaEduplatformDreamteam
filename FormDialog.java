package eduplatform.presentation.ui;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import static eduplatform.presentation.ui.Theme.*;
public final class FormDialog {
    private FormDialog(){}
    public static Map<String,String> show(Component parent,String title,String note,LinkedHashMap<String,String> fields,java.util.Set<String> multiline){
        Window owner=SwingUtilities.getWindowAncestor(parent);
        JDialog d=new JDialog(owner,title,Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root=vertical();root.setOpaque(true);root.setBackground(WHITE);pad(root,24,26,24,26);
        stack(root,Theme.title(title,23),8);if(!note.isBlank())stack(root,wrap(note,400,14,MUTED),16);
        Map<String,JTextComponentAdapter> inputs=new LinkedHashMap<>();
        for(var entry:fields.entrySet()){stack(root,Theme.title(entry.getKey(),14),5);
            if(multiline.contains(entry.getKey())){JTextArea a=area(entry.getValue(),4);JScrollPane s=scroll(a);s.setBorder(BorderFactory.createLineBorder(LINE));s.setPreferredSize(new Dimension(435,100));s.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));stack(root,s,13);inputs.put(entry.getKey(),a::getText);}
            else{JTextField f=field(new JTextField(entry.getValue()));stack(root,f,13);inputs.put(entry.getKey(),f::getText);}}
        final Map<String,String> result=new LinkedHashMap<>();boolean[] saved={false};
        JPanel buttons=horizontal(10);buttons.add(soft("Отмена",d::dispose));buttons.add(primary("Сохранить",()->{inputs.forEach((k,v)->result.put(k,v.text()));saved[0]=true;d.dispose();}));stack(root,buttons,0);
        d.setContentPane(scroll(root));d.setSize(540,Math.min(720,Math.max(300,170+fields.size()*82+multiline.size()*60)));d.setLocationRelativeTo(parent);d.setVisible(true);return saved[0]?result:null;
    }
    @FunctionalInterface private interface JTextComponentAdapter{String text();}
    public static boolean confirm(Component parent,String title,String messageText){
        JDialog d=new JDialog(SwingUtilities.getWindowAncestor(parent),title,Dialog.ModalityType.APPLICATION_MODAL);JPanel p=vertical();p.setOpaque(true);p.setBackground(WHITE);pad(p,26,26,26,26);stack(p,Theme.title(title,23),12);stack(p,wrap(messageText,380,15,MUTED),22);
        boolean[] yes={false};JPanel row=horizontal(10);row.add(soft("Отмена",d::dispose));row.add(button("Удалить",CORAL,WHITE,()->{yes[0]=true;d.dispose();}));stack(p,row,0);d.setContentPane(p);d.pack();d.setLocationRelativeTo(parent);d.setVisible(true);return yes[0];
    }
    public static void info(Component parent,String title,String text){
        JDialog d=new JDialog(SwingUtilities.getWindowAncestor(parent),title,Dialog.ModalityType.APPLICATION_MODAL);JPanel p=vertical();p.setOpaque(true);p.setBackground(WHITE);pad(p,24,24,24,24);stack(p,Theme.title(title,23),13);JTextArea a=area(text,10);a.setEditable(false);JScrollPane s=scroll(a);s.setPreferredSize(new Dimension(480,240));stack(p,s,15);stack(p,primary("Закрыть",d::dispose),0);d.setContentPane(p);d.pack();d.setLocationRelativeTo(parent);d.setVisible(true);
    }
}
