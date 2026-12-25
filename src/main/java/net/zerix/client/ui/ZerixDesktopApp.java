package net.zerix.client.ui;

import net.zerix.client.config.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Standalone desktop UI preview for ZERIX settings. Not a Minecraft in-game screen. */
public final class ZerixDesktopApp {
    private static final Color RED = new Color(220,42,55);
    private static final Color GREEN = new Color(52,220,130);
    private final PropertiesConfigStore store = new PropertiesConfigStore(new File(System.getProperty("user.home"), ".zerix/client.properties"));
    private ClientConfig config = store.load();
    private final JFrame frame = new JFrame("ZERIX CLIENT");
    private final List<JCheckBox> checks = new ArrayList<JCheckBox>();
    private JLabel status;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable(){ public void run(){ new ZerixDesktopApp().show(); }});
    }
    private void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(820,560));
        frame.setSize(980,650);
        frame.setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0,0));
        root.setBackground(new Color(13,15,20));
        root.add(new AnimatedHeader(),BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(18,18));
        body.setOpaque(false); body.setBorder(new EmptyBorder(22,28,22,28));
        JPanel nav = new JPanel(); nav.setOpaque(false); nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));
        nav.setPreferredSize(new Dimension(155,0));
        nav.add(navButton("HOME",true)); nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("MODS",false)); nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("HUD",false)); nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("CROSSHAIR",false)); nav.add(Box.createVerticalStrut(8));
        nav.add(navButton("SETTINGS",false));
        body.add(nav,BorderLayout.WEST);
        JPanel content = new JPanel(new BorderLayout(0,16));
        content.setOpaque(false);
        JLabel heading = new JLabel("CLIENT SETTINGS");
        heading.setForeground(Color.WHITE); heading.setFont(new Font("SansSerif",Font.BOLD,25));
        content.add(heading,BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(0,2,12,12)); cards.setOpaque(false);
        addToggle(cards,"Keystrokes",config.isKeystrokesEnabled());
        addToggle(cards,"CPS Counter",config.isCpsEnabled());
        addToggle(cards,"FPS Counter",config.isFpsEnabled());
        addToggle(cards,"Ping",config.isPingEnabled());
        addToggle(cards,"Coordinates XYZ",config.isCoordinatesEnabled());
        addToggle(cards,"Custom Crosshair",config.isCustomCrosshairEnabled());
        addToggle(cards,"Fullbright",config.isFullbrightEnabled());
        JPanel center = new JPanel(new BorderLayout(0,16)); center.setOpaque(false);
        center.add(cards,BorderLayout.NORTH);
        JPanel preview = new PreviewPanel(); preview.setPreferredSize(new Dimension(0,165));
        center.add(preview,BorderLayout.CENTER);
        content.add(center,BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout()); footer.setOpaque(false);
        status = new JLabel("  SETTINGS LOADED"); status.setForeground(new Color(160,170,180));
        JButton save = new JButton("SAVE SETTINGS");
        save.setFocusPainted(false); save.setForeground(Color.WHITE); save.setBackground(new Color(165,35,48));
        save.setBorder(new EmptyBorder(12,22,12,22));
        save.addActionListener(new ActionListener(){public void actionPerformed(ActionEvent e){saveSettings();}});
        footer.add(status,BorderLayout.WEST); footer.add(save,BorderLayout.EAST);
        content.add(footer,BorderLayout.SOUTH);
        body.add(content,BorderLayout.CENTER);
        root.add(body,BorderLayout.CENTER);
        frame.setContentPane(root);
        frame.getRootPane().registerKeyboardAction(new ActionListener(){public void actionPerformed(ActionEvent e){frame.dispose();}},
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
        frame.setVisible(true);
    }
    private JButton navButton(String text,boolean active){
        JButton b=new JButton(text); b.setAlignmentX(Component.LEFT_ALIGNMENT); b.setMaximumSize(new Dimension(155,42));
        b.setHorizontalAlignment(SwingConstants.LEFT); b.setFocusPainted(false);
        b.setForeground(active?GREEN:new Color(185,190,200)); b.setBackground(new Color(25,28,36));
        b.setBorder(new EmptyBorder(12,15,12,10)); return b;
    }
    private void addToggle(JPanel panel,String name,boolean selected){
        JPanel tile=new JPanel(new BorderLayout()); tile.setBackground(new Color(25,28,36));
        tile.setBorder(new EmptyBorder(14,15,14,12));
        JLabel label=new JLabel(name); label.setForeground(Color.WHITE); label.setFont(new Font("SansSerif",Font.BOLD,14));
        JCheckBox check=new JCheckBox("ON",selected); check.setOpaque(false); check.setForeground(GREEN); check.setFocusPainted(false);
        checks.add(check); check.putClientProperty("setting",name);
        tile.add(label,BorderLayout.CENTER); tile.add(check,BorderLayout.EAST); panel.add(tile);
    }
    private void saveSettings(){
        boolean[] v=new boolean[checks.size()]; for(int i=0;i<v.length;i++)v[i]=checks.get(i).isSelected();
        config=new ClientConfig(v[0],v[1],v[2],v[3],v[4],v[5],v[6],220,52);
        store.save(config); status.setText("  SAVED TO ~/.zerix/client.properties");
    }
    private static final class AnimatedHeader extends JPanel {
        private float phase=0f;
        AnimatedHeader(){
            setPreferredSize(new Dimension(0,116));
            new Timer(35,new ActionListener(){public void actionPerformed(ActionEvent e){phase+=0.012f; if(phase>1f)phase=0f; repaint();}}).start();
        }
        protected void paintComponent(Graphics g){
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(); g2.setPaint(new GradientPaint((int)(w*phase),0,new Color(72,20,32),w,h,new Color(15,55,43)));
            g2.fillRect(0,0,w,h); g2.setColor(RED); g2.setFont(new Font("SansSerif",Font.BOLD,34)); g2.drawString("ZERIX",30,57);
            g2.setColor(GREEN); g2.setFont(new Font("SansSerif",Font.BOLD,15)); g2.drawString("CLIENT  /  1.8.9",34,83);
            g2.setColor(new Color(255,255,255,35)); for(int i=0;i<18;i++){int x=(int)((i*83+phase*180)%Math.max(1,w)); int y=15+(i*29)%80; g2.fill(new Ellipse2D.Double(x,y,3,3));}
            g2.dispose();
        }
    }
    private static final class PreviewPanel extends JPanel {
        PreviewPanel(){setOpaque(false);}
        protected void paintComponent(Graphics g){
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(18,21,28)); g2.fillRoundRect(0,0,getWidth(),getHeight(),18,18);
            g2.setColor(Color.WHITE); g2.setFont(new Font("Monospaced",Font.BOLD,13));
            g2.drawString("HUD PREVIEW",18,25);
            g2.setColor(new Color(255,255,255,180)); g2.drawRoundRect(20,40,52,36,9,9); g2.drawRoundRect(20,80,52,36,9,9);
            g2.setColor(RED); g2.fillRoundRect(38,80,16,16,5,5); g2.setColor(GREEN); g2.drawString("W",42,93);
            g2.setColor(new Color(205,210,220)); g2.drawString("FPS: 144",92,58); g2.drawString("CPS: 8",92,82); g2.drawString("XYZ: 120 64 -32",92,106);
            g2.dispose();
        }
    }
}
