
package ui;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.*;

import static ui.UiStyle.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

public class DatePicker extends JPanel {

    // JCalendar提供的日期选择组件
    // 内部包含日期输入框和弹出日历的按钮
    private final JDateChooser dateChooser;

    // initialDate：初始显示的日期
    // allowEmpty：是否允许用户不设置日期
    public DatePicker(LocalDate initialDate, boolean allowEmpty) {

        setLayout(new BorderLayout(scale(6), 0));
        setOpaque(false);

        dateChooser = new JDateChooser();

        // 设置日期显示格式和日历的语言
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setLocale(Locale.CHINA);

        // 获取内部日历组件，并隐藏左侧的全年周数
        dateChooser.getJCalendar().setWeekOfYearVisible(false);

        dateChooser.setFont(font(Font.PLAIN, 16));
        dateChooser.getDateEditor().getUiComponent().setFont(font(Font.PLAIN, 16));
        dateChooser.getJCalendar().setFont(font(Font.PLAIN, 14));
        // JCalendar 自带的小位图不会随字体缩放，使用加宽的下拉按钮。
        JButton calendarButton = dateChooser.getCalendarButton();
        calendarButton.setIcon(null);
        calendarButton.setText("日历");
        calendarButton.setFont(font(Font.PLAIN, 16));
        calendarButton.setMargin(new Insets(0, 0, 0, 0));
        calendarButton.setPreferredSize(scaledSize(52, 36));
        calendarButton.getAccessibleContext().setAccessibleName("打开日历");
        dateChooser.setPreferredSize(scaledSize(190, 36));

        // 禁止手动输入日期，用户只能通过日历选择
        // 避免输入不符合要求的日期格式
        dateChooser.getDateEditor()
                .getUiComponent().setFocusable(false);
        ((JTextField) dateChooser.getDateEditor().getUiComponent()).setEditable(false);

        // 设置初始日期，修改已有任务时可以回显原日期
        setDate(initialDate);

        add(dateChooser, BorderLayout.CENTER);

        // 只有允许日期为空时，才提供清空日期的按钮
        if (allowEmpty) {

            JButton clearButton = new JButton("清空");

            // setDate(null)表示清除已选择的日期
            clearButton.addActionListener(e -> setDate(null));

            add(clearButton, BorderLayout.EAST);
        }
    }

    // 将项目使用的LocalDate转换为JCalendar使用的Date
    void setDate(LocalDate date) {

        if (date == null) {
            dateChooser.setDate(null);
            return;
        }

        // atStartOfDay：获取当天零点
        // ZoneId.systemDefault：获取系统所在时区
        // toInstant：转换为时间点
        // Date.from：根据时间点创建Date对象
        Date convertedDate = Date.from(
                date.atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        dateChooser.setDate(convertedDate);
    }

    // 获取用户选择的日期，并转换为项目使用的LocalDate
    void onChange(Runnable listener) {
        dateChooser.addPropertyChangeListener("date", e -> listener.run());
    }

    public LocalDate getDate() {

        Date selectedDate = dateChooser.getDate();

        // 没有选择日期时返回null
        if (selectedDate == null) {
            return null;
        }

        // 将Date转换为LocalDate，只保留年月日
        return selectedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}
