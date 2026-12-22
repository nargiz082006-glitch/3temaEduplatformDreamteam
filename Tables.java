package eduplatform.presentation.ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import static eduplatform.presentation.ui.Theme.*;
public final class Tables {
    private Tables(){}
    public static JTable create(String[] headers,Object[][] rows){
        JTable table=new JTable(new DefaultTableModel(rows,headers){@Override public boolean isCellEditable(int row,int column){return false;}});
        table.setFont(font(14,Font.PLAIN));table.setForeground(INK);table.setBackground(WHITE);table.setSelectionBackground(LAVENDER);table.setSelectionForeground(VIOLET);table.setRowHeight(44);table.setShowVerticalLines(false);table.setShowHorizontalLines(true);table.setGridColor(LINE);table.setFillsViewportHeight(true);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setAutoCreateRowSorter(true);
        JTableHeader h=table.getTableHeader();h.setFont(font(13,Font.BOLD));h.setBackground(new Color(0xEFEDF9));h.setForeground(MUTED);h.setReorderingAllowed(false);h.setPreferredSize(new Dimension(10,43));
        DefaultTableCellRenderer r=new DefaultTableCellRenderer(){@Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int col){
            super.getTableCellRendererComponent(t,value,selected,focus,row,col);setBorder(BorderFactory.createEmptyBorder(0,12,0,6));if(!selected)setBackground(row%2==0?WHITE:new Color(0xFAFAFD));return this;}};
        table.setDefaultRenderer(Object.class,r);return table;
    }
    public static JScrollPane panel(JTable t,int rows){JScrollPane s=scroll(t);s.setColumnHeaderView(t.getTableHeader());s.setPreferredSize(new Dimension(720,Math.max(160,Math.min(435,45*(rows+1)))));s.setMaximumSize(new Dimension(Integer.MAX_VALUE,440));return s;}
    public static int selected(JTable t){return t.getSelectedRow()<0?-1:t.convertRowIndexToModel(t.getSelectedRow());}
}
