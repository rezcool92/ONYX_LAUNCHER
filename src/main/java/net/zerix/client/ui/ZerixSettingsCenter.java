package net.zerix.client.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/** ZERIX desktop settings catalogue. Module switches persist preferences; Minecraft hooks are separate work. */
public final class ZerixSettingsCenter {
  private static final Color BG=new Color(13,15,20), PANEL=new Color(25,28,36), RED=new Color(220,42,55), GREEN=new Color(52,220,130);
  private final ModulePreferences prefs=new ModulePreferences();
  private final JFrame frame=new JFrame("ZERIX CLIENT — Settings");
  private final JPanel cards=new JPanel(new GridLayout(0,2,12,12));
  private final JTextField search=new JTextField();
  private String category="All";
  public static void main(String[] args){SwingUtilities.invokeLater(new Runnable(){public void run(){new ZerixSettingsCenter().show();}});}
  private void show(){
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);frame.setSize(1040,700);frame.setMinimumSize(new Dimension(820,560));frame.setLocationRelativeTo(null);
    JPanel root=new JPanel(new BorderLayout());root.setBackground(BG);root.add(new Header(),BorderLayout.NORTH);
    JPanel body=new JPanel(new BorderLayout(18,0));body.setOpaque(false);body.setBorder(new EmptyBorder(20,22,22,22));
    JPanel sidebar=new JPanel();sidebar.setOpaque(false);sidebar.setPreferredSize(new Dimension(175,0));sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));
    addCategory(sidebar,"All");for(String c:ModuleCatalog.categories())addCategory(sidebar,c);
    body.add(sidebar,BorderLayout.WEST);
    JPanel main=new JPanel(new BorderLayout(0,14));main.setOpaque(false);
    JPanel top=new JPanel(new BorderLayout(12,0));top.setOpaque(false);
    JLabel title=new JLabel("CLIENT MODULES & SETTINGS");title.setForeground(Color.WHITE);title.setFont(new Font("SansSerif",Font.BOLD,22));
    search.setToolTipText("Search modules");search.setBackground(PANEL);search.setForeground(Color.WHITE);search.setCaretColor(GREEN);search.setBorder(new EmptyBorder(10,12,10,12));search.setPreferredSize(new Dimension(240,40));
    search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){refresh();}public void removeUpdate(DocumentEvent e){refresh();}public void changedUpdate(DocumentEvent e){refresh();}});
    top.add(title,BorderLayout.WEST);top.add(search,BorderLayout.EAST);main.add(top,BorderLayout.NORTH);
    cards.setOpaque(false);JScrollPane scroll=new JScrollPane(cards);scroll.setBorder(null);scroll.getViewport().setBackground(BG);scroll.getVerticalScrollBar().setUnitIncrement(18);main.add(scroll,BorderLayout.CENTER);
    JLabel note=new JLabel("Preferences are saved locally. Live in-game effects require the Minecraft 1.8.9 adapter.");note.setForeground(new Color(160,170,180));note.setBorder(new EmptyBorder(8,0,0,0));main.add(note,BorderLayout.SOUTH);
    body.add(main,BorderLayout.CENTER);root.add(body,BorderLayout.CENTER);frame.setContentPane(root);
    frame.getRootPane().registerKeyboardAction(new ActionListener(){public void actionPerformed(ActionEvent e){frame.dispose();}},KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
    refresh();frame.setVisible(true);
  }
  private void addCategory(JPanel panel,final String name){
    JButton b=new JButton(name.toUpperCase(Locale.ROOT));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(175,39));b.setHorizontalAlignment(SwingConstants.LEFT);b.setFocusPainted(false);b.setForeground(Color.WHITE);b.setBackground(PANEL);b.setBorder(new EmptyBorder(10,13,10,8));
    b.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){category=name;refresh();}});panel.add(b);panel.add(Box.createVerticalStrut(6));
  }
  private void refresh(){
    if(cards==null)return;cards.removeAll();String q=search.getText().trim().toLowerCase(Locale.ROOT);
    for(final ModuleDefinition d:ModuleCatalog.all()){
      if(!category.equals("All")&&!category.equals(d.category))continue;
      if(!d.name.toLowerCase(Locale.ROOT).contains(q)&&!d.description.toLowerCase(Locale.ROOT).contains(q))continue;
      JPanel card=new JPanel(new BorderLayout(8,8));card.setBackground(PANEL);card.setBorder(new EmptyBorder(13,14,13,13));
      JLabel name=new JLabel(d.name);name.setForeground(Color.WHITE);name.setFont(new Font("SansSerif",Font.BOLD,14));
      JLabel desc=new JLabel("<html><div style='width:270px;color:#aab2bf'>"+escape(d.description)+"</div></html>");desc.setFont(new Font("SansSerif",Font.PLAIN,11));
      JPanel labels=new JPanel(new BorderLayout());labels.setOpaque(false);labels.add(name,BorderLayout.NORTH);labels.add(desc,BorderLayout.CENTER);
      JCheckBox enabled=new JCheckBox("ENABLED",prefs.isEnabled(d.name));enabled.setOpaque(false);enabled.setForeground(GREEN);enabled.setFocusPainted(false);
      enabled.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){prefs.setEnabled(d.name,((JCheckBox)e.getSource()).isSelected());}});
      card.add(labels,BorderLayout.CENTER);card.add(enabled,BorderLayout.EAST);cards.add(card);
    }
    cards.revalidate();cards.repaint();
  }
  private static String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
  private static final class Header extends JPanel{
    float phase=0;Header(){setPreferredSize(new Dimension(0,112));new javax.swing.Timer(35,new ActionListener(){public void actionPerformed(ActionEvent e){phase+=.01f;if(phase>1)phase=0;repaint();}}).start();}
    protected void paintComponent(Graphics g){Graphics2D x=(Graphics2D)g.create();x.setPaint(new GradientPaint((int)(getWidth()*phase),0,new Color(72,20,32),getWidth(),getHeight(),new Color(15,55,43)));x.fillRect(0,0,getWidth(),getHeight());x.setColor(RED);x.setFont(new Font("SansSerif",Font.BOLD,34));x.drawString("ZERIX",27,53);x.setColor(GREEN);x.setFont(new Font("SansSerif",Font.BOLD,14));x.drawString("CLIENT SETTINGS  /  JAVA 1.8.9",31,79);x.dispose();}
  }
}
