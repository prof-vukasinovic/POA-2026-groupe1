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
import fr.eidd.javalearn.controller.ExerciseView;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.view.Screen;

/**
 * Affiche UN QCM (P1). Ne parcourt plus le chapitre lui-meme :
 * c'est ExerciseController qui decide quel exercice montrer et quand.
 */
public class McqPanel extends JPanel implements ExerciseView {

    private final ExerciseController controller;

    private final JLabel question = new JLabel();
    private final JPanel choicesPanel = new JPanel();
    private ButtonGroup group = new ButtonGroup();

    public McqPanel(ExerciseController controller, NavigationController navigation) {
        super(new BorderLayout(10, 10));
        this.controller = controller;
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

    /**
     * TEMPORAIRE : garde LessonPanel/MainFrame (P2) fonctionnels tant qu'ils ne sont
     * pas rebranches sur exerciseController.startChapter(chapter). A supprimer ensuite.
     */
    @Deprecated
    public void startChapter(Chapter chapter) {
        controller.registerView(ExerciseType.MCQ, this);
        controller.setOnFinished(this::showEnd);
        controller.startChapter(chapter);
    }

    private void showEnd() {
        choicesPanel.removeAll();
        question.setText("Fin des exercices : " + controller.getCorrectCount()
                + "/" + controller.getTotal() + " bonne(s) reponse(s)");
        choicesPanel.revalidate();
        choicesPanel.repaint();
    }

    @Override
    public void showExercise(Exercise exercise, int number, int total) {
        McqExercise ex = (McqExercise) exercise;
        choicesPanel.removeAll();
        group = new ButtonGroup();
        question.setText(number + "/" + total + "  " + ex.getQuestion());
        List<String> choices = ex.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            JRadioButton rb = new JRadioButton(choices.get(i));
            rb.setActionCommand(String.valueOf(i));
            group.add(rb);
            choicesPanel.add(rb);
            choicesPanel.add(Box.createVerticalStrut(6));
        }
        choicesPanel.revalidate();
        choicesPanel.repaint();
    }

    private void validateAnswer() {
        if (controller.isFinished() || group.getSelection() == null) {
            return;
        }
        Feedback fb = controller.submit(group.getSelection().getActionCommand());
        JOptionPane.showMessageDialog(this, fb.message() + "\n\n" + fb.explanation(),
                fb.correct() ? "Correct" : "Incorrect",
                fb.correct() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        controller.next();
    }
}
