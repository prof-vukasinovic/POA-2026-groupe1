package fr.eidd.javalearn.view.exercise;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import fr.eidd.javalearn.controller.ExerciseController;
import fr.eidd.javalearn.controller.ExerciseView;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.exercise.FillBlankExercise;
import fr.eidd.javalearn.view.Screen;

/** Exercice texte a trous. (P2) */
public class FillBlankPanel extends JPanel implements ExerciseView {

    private final ExerciseController controller;

    private final JLabel title = new JLabel();
    private final JTextArea codeArea = new JTextArea();
    private final JTextField answerField = new JTextField(15);
   
    public FillBlankPanel(ExerciseController controller, NavigationController navigation) {
       super(new BorderLayout(10, 10));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        title.putClientProperty("FlatLaf.styleClass", "h2");

        codeArea.setEditable(false);
        codeArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));

        JPanel answerRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        answerRow.add(new JLabel("Ta réponse (le trou ___) :"));
        answerRow.add(answerField);

        JButton back = new JButton("Chapitres");
        back.addActionListener(e -> navigation.show(Screen.CHAPTERS));
        JButton validate = new JButton("Valider");
        validate.addActionListener(e -> validateAnswer());
        answerField.addActionListener(e -> validateAnswer());   // touche Entrée
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(back);
        buttons.add(validate);

        JPanel south = new JPanel(new BorderLayout());
        south.add(answerRow, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(codeArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void showExercise(Exercise exercise, int number, int total) {
        FillBlankExercise ex = (FillBlankExercise) exercise;
        title.setText(number + "/" + total + "  Complète le code");
        codeArea.setText(ex.getCode());
        codeArea.setCaretPosition(0);
        answerField.setText("");
        answerField.requestFocusInWindow();
    }

    private void validateAnswer() {
        String answer = answerField.getText();
        if (controller.isFinished() || answer.isBlank()) {
            return;   // rien à corriger : on ne compte pas une réponse vide comme un échec
        }
        Feedback fb = controller.submit(answer);
        JOptionPane.showMessageDialog(this, fb.message() + "\n\n" + fb.explanation(),
                fb.correct() ? "Correct" : "Incorrect",
                fb.correct() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        controller.next();
    }
}