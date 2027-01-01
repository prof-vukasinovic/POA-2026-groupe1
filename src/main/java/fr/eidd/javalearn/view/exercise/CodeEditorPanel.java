package fr.eidd.javalearn.view.exercise;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

import fr.eidd.javalearn.controller.CodeExerciseController;
import fr.eidd.javalearn.controller.ExerciseController;
import fr.eidd.javalearn.controller.ExerciseView;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.exercise.FixBugExercise;
import fr.eidd.javalearn.model.exercise.WriteCodeExercise;
import fr.eidd.javalearn.view.Screen;

/**
 * Affiche UN exercice de code (P4) : FIX_BUG (code a corriger) ou WRITE_CODE
 * (code a ecrire). ExerciseController decide quel exercice montrer ; ce panneau
 * lance le code dans un SwingWorker et enregistre le resultat au clic sur "Suivant".
 */
public class CodeEditorPanel extends JPanel implements ExerciseView {

    private final CodeExerciseController controller;
    private final ExerciseController exerciseController;

    private final JLabel title = new JLabel();
    private final JTextArea codeArea = new JTextArea(14, 50);
    private final JTextArea resultArea = new JTextArea(6, 50);
    private final JButton hintButton = new JButton("Indice");
    private final JButton runButton = new JButton("Exécuter");
    private final JButton nextButton = new JButton("Suivant");

    /** Exercice affiche. */
    private Exercise current;
    /** Resultat de la derniere execution, null si l'eleve n'a pas encore execute. */
    private Feedback lastFeedback;

    public CodeEditorPanel(CodeExerciseController controller, ExerciseController exerciseController,
                           NavigationController navigation) {
        super(new BorderLayout(10, 10));
        this.controller = controller;
        this.exerciseController = exerciseController;
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        title.putClientProperty("FlatLaf.styleClass", "h2");
        codeArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        codeArea.setTabSize(4);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);

        JButton back = new JButton("Chapitres");
        back.addActionListener(e -> navigation.show(Screen.CHAPTERS));
        hintButton.addActionListener(e -> showHint());
        runButton.addActionListener(e -> run());
        nextButton.addActionListener(e -> next());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(back);
        buttons.add(hintButton);
        buttons.add(runButton);
        buttons.add(nextButton);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.add(buttons, BorderLayout.NORTH);
        south.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(codeArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void showExercise(Exercise exercise, int number, int total) {
        current = exercise;
        lastFeedback = null;
        resultArea.setText("");
        runButton.setEnabled(true);
        nextButton.setEnabled(true);
        codeArea.setEditable(true);
        String position = number + "/" + total + "  ";
        if (exercise instanceof FixBugExercise fix) {
            title.setText(position + "Corrige le bug de ce programme");
            codeArea.setText(fix.getCode());
            hintButton.setVisible(fix.getHint() != null);
        } else if (exercise instanceof WriteCodeExercise write) {
            String enonce = write.getStatement().replace("&", "&amp;").replace("<", "&lt;");
            title.setText("<html>" + position + enonce + "</html>");
            codeArea.setText(write.getStarterCode());
            hintButton.setVisible(false);
        }
        codeArea.setCaretPosition(0);
    }

    /** Enregistre le resultat (rate si jamais execute) puis passe a l'exercice suivant. */
    private void next() {
        if (current == null) {
            return;
        }
        exerciseController.record(lastFeedback != null ? lastFeedback
                : new Feedback(false, "Non execute", current.getExplanation()));
        current = null;
        exerciseController.next();
    }

    private void showHint() {
        if (current instanceof FixBugExercise fix && fix.getHint() != null) {
            resultArea.setText("Indice : " + fix.getHint());
        }
    }

    private void run() {
        if (current == null) {
            return;
        }
        Exercise exercise = current;
        String source = codeArea.getText();
        runButton.setEnabled(false);
        nextButton.setEnabled(false);
        resultArea.setText("Exécution en cours...");

        // Le code de l'eleve tourne hors du thread de l'interface : la fenetre ne se fige pas
        new SwingWorker<Feedback, Void>() {
            @Override
            protected Feedback doInBackground() {
                return controller.run(exercise, source);
            }

            @Override
            protected void done() {
                // L'eleve a change d'exercice pendant l'execution : on ignore ce resultat
                if (current != exercise) {
                    return;
                }
                try {
                    Feedback fb = get();
                    lastFeedback = fb;
                    String text = fb.message();
                    // L'explication n'apparait qu'apres une bonne reponse : elle donnerait la solution
                    if (fb.correct() && fb.explanation() != null) {
                        text += "\n\n" + fb.explanation();
                    }
                    resultArea.setText(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    resultArea.setText("Exécution interrompue.");
                } catch (ExecutionException e) {
                    resultArea.setText("Erreur interne : " + e.getCause().getMessage());
                } finally {
                    runButton.setEnabled(true);
                    nextButton.setEnabled(true);
                }
            }
        }.execute();
    }
}