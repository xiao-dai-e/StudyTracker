package ui;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.Rectangle;

class ScrollablePanel extends JPanel implements Scrollable {
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return UiStyle.scale(16);
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(UiStyle.scale(16), visible.height - UiStyle.scale(16));
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        // 内容宽度跟随可视区域，长文本不会把卡片按钮或图表推到窗口外。
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        // 高度够用时填满区域。空间不足时保留内容高度，允许上下滚动。
        return getParent() instanceof JViewport && getPreferredSize().height <= getParent().getHeight();
    }
}
