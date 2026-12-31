package fr.eidd.javalearn.view.exercise;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

import fr.eidd.javalearn.controller.CodeExerciseController;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.exercise.FixBugExercise;
import fr.eidd.javalearn.model.exercise.WriteCodeExercise;
import fr.eidd.javalearn.view.Screen;

/**
 * Affiche les exercices de code d'un chapitre un par un (P4) :
 * FIX_BUG (code a corriger) et WRITE_CODE (code a ecrire).
 * Le code de l'eleve est lance dans un SwingWorker.
 */
public class CodeEditorPanel extends JPanel {

    private final CodeExerciseController controller;

    private final JLabel title = new JLabel();
    private final JTextArea codeArea = new JTextArea(14, 50);
    private final JTextArea resultArea = new JTextArea(6, 50);
    private final JButton hintButton = new JButton("Indice");
    private final JButton runButton = new JButton("Exécuter");
    private final JButton nextButton = new JButton("Suivant");

    private List<Exercise> exercises = List.of();
    private int index;
    private Chapter chapter;

    public CodeEditorPanel(CodeExerciseController controller, NavigationController navigation) {
        super(new BorderLayout(10, 10));
        this.controller = controller;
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
        nextButton.addActionListener(e -> {
            index++;
            showCurrent();
        });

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

    public void startChapter(Chapter chapter) {
        this.chapter = chapter;
        this.exercises = chapter.getExercises().stream()
                .filter(e -> e instanceof FixBugExercise || e instanceof WriteCodeExercise)
                .toList();
        this.index = 0;
        showCurrent();
    }

    private void showCurrent() {
        resultArea.setText("");
        boolean finished = index >= exercises.size();
        runButton.setEnabled(!finished);
        nextButton.setEnabled(!finished);
        codeArea.setEditable(!finished);
        if (finished) {
            title.setText("Fin des exercices de code de ce chapitre");
            codeArea.setText("");
            hintButton.setVisible(false);
            return;
        }
        Exercise ex = exercises.get(index);
        String position = (index + 1) + "/" + exercises.size() + "  ";
        if (ex instanceof FixBugExercise fix) {
            title.setText(position + "Corrige le bug de ce programme");
            codeArea.setText(fix.getCode());
            hintButton.setVisible(true);
        } else if (ex instanceof WriteCodeExercise write) {
            String enonce = write.getStatement().replace("&", "&amp;").replace("<", "&lt;");
            title.setText("<html>" + position + enonce + "</html>");
            codeArea.setText(write.getStarterCode());
            hintButton.setVisible(false);
        }
        codeArea.setCaretPosition(0);
    }

    private void showHint() {
        if (index < exercises.size() && exercises.get(index) instanceof FixBugExercise fix
                && fix.getHint() != null) {
            resultArea.setText("Indice : " + fix.getHint());
        }
    }

    private void run() {
        if (index >= exercises.size()) {
            return;
        }
        Exercise current = exercises.get(index);
        Chapter currentChapter = chapter;
        String source = codeArea.getText();
        runButton.setEnabled(false);
        nextButton.setEnabled(false);
        resultArea.setText("Exécution en cours...");

        // Le code de l'eleve tourne hors du thread de l'interface : la fenetre ne se fige pas
        new SwingWorker<Feedback, Void>() {
            @Override
            protected Feedback doInBackground() {
                return controller.submit(currentChapter, current, source);
            }

            @Override
            protected void done() {
                // L'eleve a change d'exercice pendant l'execution : on ignore ce resultat
                if (index >= exercises.size() || exercises.get(index) != current) {
                    return;
                }
                try {
                    Feedback fb = get();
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