package fr.eidd.javalearn.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;

import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.view.exercise.McqPanel;

/** Liste des chapitres. (P2) */
public class ChapterMenuPanel extends JPanel {

    public ChapterMenuPanel(List<Chapter> chapters, LessonPanel lessonPanel,
                            McqPanel mcqPanel, NavigationController navigation) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Chapitres");
        title.putClientProperty("FlatLaf.styleClass", "h1");
        add(title, BorderLayout.NORTH);

        JList<Chapter> list = new JList<>(chapters.toArray(new Chapter[0]));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value,
                int index, boolean selected, boolean focus) {
            super.getListCellRendererComponent(l, value, index, selected, focus);
            Chapter c = (Chapter) value;
            setText((index + 1) + ". " + c.getTitle());
            return this;
        }
    });
        add(new JScrollPane(list), BorderLayout.CENTER);

        JButton lesson = new JButton("Lire la leçon");
        lesson.addActionListener(e -> {
            Chapter c = list.getSelectedValue();
            if (c != null) {
                lessonPanel.showChapter(c, mcqPanel);
                navigation.show(Screen.LESSON);
            }
        });
        JButton dashboard = new JButton("Tableau de bord");
        dashboard.addActionListener(e -> navigation.show(Screen.DASHBOARD));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(dashboard);
        buttons.add(lesson);
        add(buttons, BorderLayout.SOUTH);
    }
}
