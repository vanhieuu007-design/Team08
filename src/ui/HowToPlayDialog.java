package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Visual, beginner-friendly guide to every chess piece and the special rules. */
public final class HowToPlayDialog {
    private static final Color BG = new Color(0x0B1020), CARD = new Color(0x171F35);
    private static final Color GOLD = new Color(0xF4C96B), MUTED = new Color(0xB9C3D8);
    private HowToPlayDialog() {}

    public static void show(Window owner) {
        JDialog dialog = new JDialog(owner, "Chess_Team8 · How to Play", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(22, 24, 20, 24));

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 5)); heading.setOpaque(false);
        JLabel eyebrow = label("THE BEGINNER'S FIELD GUIDE", 11, GOLD, Font.BOLD);
        JLabel title = label("LEARN HOW EVERY PIECE MOVES", 25, Color.WHITE, Font.BOLD);
        JLabel sub = label("Choose a piece, understand its movement, then use the special rules below.", 13, MUTED, Font.PLAIN);
        heading.add(eyebrow); heading.add(title); heading.add(sub); root.add(heading, BorderLayout.NORTH);

        JPanel pieces = new JPanel(new GridLayout(2, 3, 12, 12)); pieces.setOpaque(false);
        pieces.add(piece("♙", "PAWN · TỐT", "Đi thẳng 1 ô. Ở nước đầu tiên, tốt có thể đi 2 ô nếu đường trống. Ăn chéo 1 ô; không ăn quân ở ngay phía trước.", "pawn"));
        pieces.add(piece("♖", "ROOK · XE", "Đi ngang hoặc dọc bao nhiêu ô tùy ý. Không thể nhảy qua quân khác.", "rook"));
        pieces.add(piece("♘", "KNIGHT · MÃ", "Đi theo hình chữ L: 2 ô theo một hướng rồi 1 ô vuông góc. Đây là quân duy nhất nhảy qua quân khác.", "knight"));
        pieces.add(piece("♗", "BISHOP · TƯỢNG", "Đi chéo bao nhiêu ô tùy ý. Mỗi tượng luôn ở trên một màu ô trong suốt ván cờ.", "bishop"));
        pieces.add(piece("♕", "QUEEN · HẬU", "Kết hợp Xe và Tượng: đi ngang, dọc hoặc chéo bao nhiêu ô tùy ý; không được nhảy qua quân.", "queen"));
        pieces.add(piece("♔", "KING · VUA", "Đi 1 ô theo mọi hướng. Vua không được đi vào ô đang bị quân đối phương tấn công.", "king"));
        root.add(pieces, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 8)); footer.setOpaque(false);
        JTextArea special = new JTextArea(
                "SPECIAL RULES\n" +
                "• Nhập thành: vua đi 2 ô về phía Xe, Xe nhảy qua đứng cạnh vua; chỉ hợp lệ khi cả hai chưa di chuyển, đường trống và vua không đi qua ô bị chiếu.\n" +
                "• Bắt tốt qua đường (en passant): ngay sau khi tốt đối phương đi 2 ô, tốt của bạn có thể bắt nó như thể nó chỉ đi 1 ô.\n" +
                "• Phong cấp: khi tốt tới hàng cuối, bắt buộc đổi thành Hậu, Xe, Tượng hoặc Mã.\n" +
                "• Chiếu: vua đang bị tấn công. Chiếu hết: không còn nước hợp lệ để thoát — ván cờ kết thúc.");
        special.setEditable(false); special.setLineWrap(true); special.setWrapStyleWord(true);
        special.setForeground(new Color(0xE5E9F4)); special.setBackground(new Color(0x202A43));
        special.setFont(new Font("SansSerif", Font.PLAIN, 12)); special.setBorder(new EmptyBorder(12, 14, 12, 14));
        footer.add(special, BorderLayout.CENTER);
        JButton close = new JButton("GOT IT  ·  LET'S PLAY"); close.setFocusPainted(false); close.setForeground(new Color(0x151522));
        close.setBackground(GOLD); close.setFont(new Font("SansSerif", Font.BOLD, 13)); close.setBorder(new EmptyBorder(10, 18, 10, 18));
        close.addActionListener(e -> dialog.dispose()); footer.add(close, BorderLayout.SOUTH);
        root.add(footer, BorderLayout.SOUTH);
        dialog.setContentPane(root); dialog.setSize(1040, 820); dialog.setMinimumSize(new Dimension(900, 700));
        dialog.setLocationRelativeTo(owner); dialog.setVisible(true);
    }

    private static JPanel piece(String glyph, String name, String description, String type) {
        JPanel card = new JPanel(new BorderLayout(10, 5)); card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x34415F)), new EmptyBorder(10, 10, 10, 10)));
        JPanel top = new JPanel(new BorderLayout(8, 0)); top.setOpaque(false);
        JLabel icon = label(glyph, 34, Color.WHITE, Font.PLAIN); icon.setHorizontalAlignment(SwingConstants.CENTER); icon.setPreferredSize(new Dimension(42, 44));
        JLabel heading = label(name, 12, GOLD, Font.BOLD); top.add(icon, BorderLayout.WEST); top.add(heading, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);
        JTextArea text = new JTextArea(description); text.setEditable(false); text.setLineWrap(true); text.setWrapStyleWord(true);
        text.setOpaque(false); text.setForeground(new Color(0xD1D9E8)); text.setFont(new Font("SansSerif", Font.PLAIN, 11));
        card.add(text, BorderLayout.CENTER);
        MovementDiagram diagram = new MovementDiagram(type); diagram.setPreferredSize(new Dimension(120, 88)); card.add(diagram, BorderLayout.SOUTH);
        return card;
    }
    private static JLabel label(String text, int size, Color color, int style) {
        JLabel l = new JLabel(text); l.setForeground(color); l.setFont(new Font("SansSerif", style, size)); return l;
    }

    /** Mini 5x5 movement map: center is the piece; glowing squares show its basic reach. */
    private static final class MovementDiagram extends JPanel {
        private final String type;
        MovementDiagram(String type) { this.type = type; setOpaque(false); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics); Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cell = Math.max(13, Math.min(getWidth()/5, getHeight()/5)); int ox=(getWidth()-cell*5)/2, oy=(getHeight()-cell*5)/2;
            for(int r=0;r<5;r++) for(int c=0;c<5;c++) {
                int dx=c-2, dy=r-2; boolean center=dx==0&&dy==0; boolean hit=reach(dx,dy);
                g.setColor((r+c)%2==0?new Color(0x293650):new Color(0x202B42)); g.fillRoundRect(ox+c*cell,oy+r*cell,cell-1,cell-1,4,4);
                if(hit){g.setColor(new Color(0x4D,0xE2,0xC1,150));g.fillRoundRect(ox+c*cell+2,oy+r*cell+2,cell-5,cell-5,5,5);}
                if(center){g.setColor(GOLD);g.fillOval(ox+c*cell+cell/4,oy+r*cell+cell/4,cell/2,cell/2);}
            }
            g.dispose();
        }
        private boolean reach(int x,int y) {
            if(x==0&&y==0)return false;
            switch(type){
                case "pawn": return (x==0&&y==-1)||(Math.abs(x)==1&&y==-1);
                case "rook": return x==0||y==0;
                case "bishop": return Math.abs(x)==Math.abs(y);
                case "queen": return x==0||y==0||Math.abs(x)==Math.abs(y);
                case "king": return Math.max(Math.abs(x),Math.abs(y))==1;
                case "knight": return Math.abs(x)*Math.abs(y)==2;
                default:return false;
            }
        }
    }
}
