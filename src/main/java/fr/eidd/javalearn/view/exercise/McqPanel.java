package fr.eidd.javalearn.view.exercise;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import fr.eidd.javalearn.controller.ExerciseController;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.view.Screen;

/**
 * Affiche les QCM d'un chapitre un par un (P1).
 * Pour l'instant il ne parcourt que les McqExercise ; les autres types
 * auront leur propre panel (FillBlankPanel P2, CodeEditorPanel P4).
 */
public class McqPanel extends JPanel {

    private final ExerciseController controller;
    private final NavigationController navigation;

    private final JLabel question = new JLabel();
    private final JPanel choicesPanel = new JPanel();
    private ButtonGroup group = new ButtonGroup();

    private Chapter chapter;
    private List<McqExercise> exercises = List.of();
    private int index;

    public McqPanel(ExerciseController controller, NavigationController navigation) {
        super(new BorderLayout(10, 10));
        this.controller = controller;
        this.navigation = navigation;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        question.putClientProperty("FlatLaf.styleClass", "h2");
        choicesPanel.setLayout(new BoxLayout(choicesPanel, BoxLayout.Y_AXIS));

        JButton back = new JButton("Chapitres");
        back.addActionListener(e -> navigation.show(Screen.CHAPTERS));
        JButton validate = new JButton("Valider");
        validate.addActionListener(e -> validateAnswer());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(back);
        buttons.add(validate);

        add(question, BorderLayout.NORTH);
        add(choicesPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void startChapter(Chapter chapter) {
        this.chapter = chapter;
        this.exercises = chapter.getExercises().stream()
                .filter(McqExercise.class::isInstance)
                .map(McqExercise.class::cast)
                .toList();
        this.index = 0;
        showCurrent();
    }

    private void showCurrent() {
        choicesPanel.removeAll();
        group = new ButtonGroup();
        if (index >= exercises.size()) {
            question.setText("Fin des QCM de ce chapitre");
        } else {
            McqExercise ex = exercises.get(index);
            question.setText((index + 1) + "/" + exercises.size() + "  " + ex.getQuestion());
            List<String> choices = ex.getChoices();
            for (int i = 0; i < choices.size(); i++) {
                JRadioButton rb = new JRadioButton(choices.get(i));
                rb.setActionCommand(String.valueOf(i));
                group.add(rb);
                choicesPanel.add(rb);
                choicesPanel.add(Box.createVerticalStrut(6));
            }
        }
        choicesPanel.revalidate();
        choicesPanel.repaint();
    }

    private void validateAnswer() {
        if (index >= exercises.size() || group.getSelection() == null) {
            return;
        }
        Exercise ex = exercises.get(index);
        Feedback fb = controller.submit(chapter, ex, group.getSelection().getActionCommand());
        JOptionPane.showMessageDialog(this, fb.message() + "\n\n" + fb.explanation(),
                fb.correct() ? "Correct" : "Incorrect",
                fb.correct() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        index++;
        showCurrent();
    }
}
