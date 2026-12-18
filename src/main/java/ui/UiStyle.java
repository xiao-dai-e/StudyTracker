package ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.UIManager;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.font.TextAttribute;
import java.util.Collections;

final class UiStyle {

    private UiStyle() {
    }

    static final Color ACCENT = new Color(49, 94, 176);
    static final Color MUTED = new Color(92, 108, 129);
    static final Color CARD_DETAIL = new Color(73, 89, 110);
    private static final Color[] PASTELS = {
            new Color(0xDCEAF8), new Color(0xDDF1E6), new Color(0xE9E2F6),
            new Color(0xFAECCC), new Color(0xF7DFE3), new Color(0xF8E3D3),
            new Color(0xDCEFEB)
    };

    // 七种底色依次为蓝、绿、紫、黄、粉、橘、青。图表使用对应的加深色。
    private static final Color[] CHART_COLORS = {
            new Color(0x6596CE), new Color(0x74BB93), new Color(0xA08AD2),
            new Color(0xE6BD58), new Color(0xD78099), new Color(0xE89D69),
            new Color(0x409EAA)
    };

    static Color pastel(int index) {
        return PASTELS[Math.floorMod(index, PASTELS.length)];
    }

    static Color chartColor(int index) {
        Color base = CHART_COLORS[Math.floorMod(index, CHART_COLORS.length)];
        // 超过七个类别时，在同色系中通过明度区分。
        switch ((index / CHART_COLORS.length) % 3) {
            case 1: return base.darker();
            case 2: return new Color((base.getRed() + 255) / 2,
                    (base.getGreen() + 255) / 2, (base.getBlue() + 255) / 2);
            default: return base;
        }
    }

    static Font completedFont(Font font) {
        return font.deriveFont(Collections.singletonMap(
                TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON));
    }

    // 只依赖存档中已有的 ID，排序、筛选和重新加载都不改变配色。
    static Color itemColor(int id, boolean muted) {
        Color color = pastel(id - 1);
        if (!muted) return color;
        // 混入浅灰，保留原色调。
        return new Color((color.getRed() + 2 * 242) / 3,
                (color.getGreen() + 2 * 244) / 3, (color.getBlue() + 2 * 247) / 3);
    }

    static JButton dateArrow(boolean forward, String description) {
        JButton arrow = new JButton(forward ? "›" : "‹");
        arrow.setPreferredSize(scaledSize(32, 32));
        arrow.setMargin(new Insets(0, 0, 0, 0));
        arrow.setFont(font(Font.BOLD, 20));
        arrow.setForeground(ACCENT);
        arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        arrow.setToolTipText(description);
        arrow.getAccessibleContext().setAccessibleName(description);
        return arrow;
    }

    static JButton cardAction(String text, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(foreground);
        button.setMargin(new Insets(4, 10, 4, 10));
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // FlatLaf 的纯文本提示支持换行，长标题也能在小屏幕内读完。
    static String titleTip(java.awt.Component source, String title) {
        if (title == null || title.isEmpty()) return null;
        FontMetrics metrics = source.getFontMetrics(UIManager.getFont("ToolTip.font"));
        int limit = scale(540);
        if (metrics.stringWidth(title) <= limit) return title;
        StringBuilder lines = new StringBuilder();
        int width = 0;
        for (int i = 0; i < title.length();) {
            int code = title.codePointAt(i);
            int advance = metrics.charWidth(code);
            if (width + advance > limit) {
                lines.append('\n');
                width = 0;
            }
            lines.appendCodePoint(code);
            width += advance;
            i += Character.charCount(code);
        }
        return lines.toString();
    }

    static javax.swing.JPanel surface(java.awt.LayoutManager layout) {
        javax.swing.JPanel panel = new javax.swing.JPanel(layout) {
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D pen = (java.awt.Graphics2D) g.create();
                pen.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(getBackground());
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), scale(18), scale(18));
                pen.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    static void install() {
        FlatLightLaf.setup();

        // 保留 FlatLaf 原生 defaultFont。Java 8 下 FlatLaf 用它与 Windows 系统字体计算缩放。
        // 单独设置各类控件的字体，使手动绘制的标题和标准控件使用同一缩放比例。
        FontUIResource normal = new FontUIResource(font(Font.PLAIN, 16));
        for (String component : new String[]{"Label", "Button", "CheckBox", "ComboBox",
                "List", "TextField", "FormattedTextField", "TextArea", "Spinner",
                "OptionPane", "ToolTip", "MenuItem", "ToggleButton"}) {
            UIManager.put(component + ".font", normal);
        }

        UIManager.put("Button.arc", 16);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Button.hoverBackground", new java.awt.Color(232, 240, 255));
        UIManager.put("OptionPane.okButtonText", "确定");
        UIManager.put("OptionPane.cancelButtonText", "取消");
        UIManager.put("ScrollBar.thumbArc", 12);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.minimumHeight", 32);
        UIManager.put("Button.minimumHeight", 32);
    }

    static int scale(int value) {
        return UIScale.scale(value);
    }

    static Font font(int style, int size) {
        return new Font("Microsoft YaHei", style, scale(size));
    }

    static Dimension scaledSize(int width, int height) {
        return new Dimension(scale(width), scale(height));
    }

    static EmptyBorder padding(int top, int left, int bottom, int right) {
        return new EmptyBorder(scale(top), scale(left), scale(bottom), scale(right));
    }
}
