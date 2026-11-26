package fr.eidd.javalearn.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.view.exercise.McqPanel;

/** Affiche la lecon d'un chapitre. (P2) */
public class LessonPanel extends JPanel {

    private final JLabel title = new JLabel();
    private final JTextArea content = new JTextArea();
    private Chapter chapter;
    private McqPanel mcqPanel;

    public LessonPanel(NavigationController navigation) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        title.putClientProperty("FlatLaf.styleClass", "h1");
        content.setEditable(false);
        content.setLineWrap(true);
        content.setWrapStyleWord(true);

        JButton back = new JButton("Retour");
        back.addActionListener(e -> navigation.show(Screen.CHAPTERS));
        JButton start = new JButton("Commencer les exercices");
        start.addActionListener(e -> {
            mcqPanel.startChapter(chapter);
            navigation.show(Screen.EXERCISE);
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(back);
        buttons.add(start);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(content), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void showChapter(Chapter chapter, McqPanel mcqPanel) {
        this.chapter = chapter;
        this.mcqPanel = mcqPanel;
        title.setText(chapter.getLesson().title());
        content.setText(chapter.getLesson().content());
        content.setCaretPosition(0);
    }
}
