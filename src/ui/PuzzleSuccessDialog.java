package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Animated success celebration shown after a correct tactical solution. */
public final class PuzzleSuccessDialog {
    private PuzzleSuccessDialog() {}

    public static void show(Window owner, String title, String explanation, int solved, int total, Runnable next) {
        JDialog dialog = new JDialog(owner, "Puzzle solved!", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        CelebrationPanel scene = new CelebrationPanel();
        scene.setLayout(new BorderLayout());
        scene.setBorder(new EmptyBorder(28, 34, 25, 34));

        JPanel content = new JPanel(); content.setOpaque(false); content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel crown = centered("✦   ♛   ✦", 42, new Color(0xFFE39A), Font.PLAIN);
        JLabel badge = centered("TACTICAL VICTORY", 12, new Color(0x7CF5D0), Font.BOLD);
        JLabel headline = centered("PUZZLE SOLVED!", 30, Color.WHITE, Font.BOLD);
        JLabel puzzleName = centered(title, 16, new Color(0xF7D78A), Font.BOLD);
        JLabel score = centered("✧  " + solved + " / " + total + " CHALLENGES CLEARED  ✧", 12, new Color(0xC8D3E8), Font.BOLD);
        JTextArea details = new JTextArea(explanation); details.setEditable(false); details.setLineWrap(true); details.setWrapStyleWord(true);
        details.setOpaque(false); details.setForeground(new Color(0xE5EAF5)); details.setFont(new Font("SansSerif", Font.PLAIN, 14));
        details.setAlignmentX(Component.CENTER_ALIGNMENT); details.setMaximumSize(new Dimension(460, 90)); details.setBorder(new EmptyBorder(12, 8, 12, 8));
        for (JComponent c : new JComponent[]{crown,badge,headline,puzzleName,score}) { c.setAlignmentX(Component.CENTER_ALIGNMENT); content.add(c); content.add(Box.createVerticalStrut(8)); }
        content.add(Box.createVerticalStrut(8)); content.add(details); content.add(Box.createVerticalStrut(14));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0)); buttons.setOpaque(false);
        JButton continueButton = new JButton("NEXT CHALLENGE  →"); style(continueButton, new Color(0xF4D17C), new Color(0x15192A));
        JButton closeButton = new JButton("BACK TO BOARD"); style(closeButton, new Color(0x293653), Color.WHITE);
        continueButton.addActionListener(e -> { dialog.dispose(); next.run(); }); closeButton.addActionListener(e -> dialog.dispose());
        buttons.add(closeButton); buttons.add(continueButton); content.add(buttons);
        scene.add(content, BorderLayout.CENTER);
        dialog.setContentPane(scene); dialog.setSize(560, 480); dialog.setLocationRelativeTo(owner);
        Timer timer = new Timer(30, e -> scene.advance()); timer.start();
        dialog.addWindowListener(new java.awt.event.WindowAdapter(){@Override public void windowClosed(java.awt.event.WindowEvent e){timer.stop();}});
        dialog.setVisible(true);
    }

    private static void style(JButton b, Color bg, Color fg) { b.setFocusPainted(false); b.setBorder(new EmptyBorder(11,18,11,18)); b.setBackground(bg); b.setForeground(fg); b.setFont(new Font("SansSerif",Font.BOLD,12)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
    private static JLabel centered(String text,int size,Color color,int style){JLabel l=new JLabel(text,SwingConstants.CENTER);l.setForeground(color);l.setFont(new Font("SansSerif",style,size));return l;}

    private static final class CelebrationPanel extends JPanel {
        private static final Color[] COLORS={new Color(0xFFE08A),new Color(0x62EBC7),new Color(0xB88CFF),new Color(0xFFFFFF),new Color(0xFF8EAA)};
        private final List<Particle> particles=new ArrayList<>(); private final Random random=new Random(); private double phase;
        CelebrationPanel(){setOpaque(true);for(int i=0;i<105;i++)particles.add(new Particle(random.nextDouble(),random.nextDouble(),(random.nextDouble()-.5)*.006,.002+random.nextDouble()*.009,random.nextInt(COLORS.length),3+random.nextInt(5)));}
        void advance(){phase+=.045;for(Particle p:particles){p.x+=p.vx+Math.sin(phase+p.seed)*.0015;p.y+=p.vy;if(p.y>1.05){p.y=-.05;p.x=random.nextDouble();}}repaint();}
        @Override protected void paintComponent(Graphics graphics){super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int w=getWidth(),h=getHeight();g.setPaint(new GradientPaint(0,0,new Color(0x101A32),w,h,new Color(0x321B4B)));g.fillRect(0,0,w,h);
            float pulse=(float)(.5+.5*Math.sin(phase*1.4));g.setColor(new Color(255,207,112,35+(int)(pulse*28)));g.fill(new Ellipse2D.Double(w*.25,h*.03,w*.5,h*.42));
            for(Particle p:particles){g.setColor(COLORS[p.color]);g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,.45f+(float)(.45*Math.sin(phase+p.seed))));int x=(int)(p.x*w),y=(int)(p.y*h);g.fillRoundRect(x,y,p.size,p.size*2,3,3);}g.setComposite(AlphaComposite.SrcOver);g.setColor(new Color(255,226,160,85));g.setStroke(new BasicStroke(1.2f));g.drawRoundRect(8,8,w-16,h-16,22,22);g.dispose();}
    }
    private static final class Particle {double x,y,vx,vy,seed;int color,size;Particle(double x,double y,double vx,double vy,int color,int size){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.color=color;this.size=size;seed=Math.random()*Math.PI*2;}}
}
