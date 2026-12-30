package fr.eidd.javalearn.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.model.User;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.service.ProgressListener;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;

class ExerciseControllerTest {

    /** Faux panneau : retient ce qu'on lui a demande d'afficher. */
    static class FakeView implements ExerciseView {
        final List<Exercise> shown = new ArrayList<>();
        @Override
        public void showExercise(Exercise exercise, int number, int total) {
            shown.add(exercise);
        }
    }

    /** Faux exercice d'un autre type que QCM (le vrai FillBlank n'a pas de constructeur de test). */
    static class FakeExercise extends Exercise {
        FakeExercise(String id, ExerciseType type) {
            this.id = id;
            this.type = type;
        }
        @Override
        protected boolean isCorrect(String normalizedAnswer) {
            return "ok".equals(normalizedAnswer);
        }
    }

    /** Faux service de progression : ne fait rien. */
    static class NoProgress implements ProgressService {
        @Override public void record(String u, String c, String e, boolean ok) { }
        @Override public double completion(String u, String c) { return 0; }
        @Override public List<String> toReview(String u) { return List.of(); }
        @Override public void addListener(ProgressListener l) { }
    }

    private ExerciseController controller;
    private FakeView mcqView;
    private FakeView fillView;
    private final List<ExerciseType> shownTypes = new ArrayList<>();
    private boolean finished;

    private final McqExercise qcm = new McqExercise("q1", "2+2 ?", List.of("3", "4"), 1, "4");
    private final Exercise trous = new FakeExercise("t1", ExerciseType.FILL_BLANK);
    private final Exercise code = new FakeExercise("c1", ExerciseType.WRITE_CODE);

    @BeforeEach
    void setUp() {
        controller = new ExerciseController(new NoProgress());
        mcqView = new FakeView();
        fillView = new FakeView();
        controller.registerView(ExerciseType.MCQ, mcqView);
        controller.registerView(ExerciseType.FILL_BLANK, fillView);
        controller.setOnShowType(shownTypes::add);
        controller.setOnFinished(() -> finished = true);
    }

    private Chapter chapterWith(Exercise... exercises) {
        Chapter chapter = new Chapter();
        chapter.getExercises().addAll(List.of(exercises));
        return chapter;
    }

    @Test
    void chaqueExerciseVaAuPanneauDeSonType() {
        controller.startChapter(chapterWith(qcm, trous));
        assertSame(qcm, mcqView.shown.get(0));

        controller.submit("1");
        controller.next();

        assertSame(trous, fillView.shown.get(0));
        assertEquals(List.of(ExerciseType.MCQ, ExerciseType.FILL_BLANK), shownTypes);
    }

    @Test
    void typeSansPanneauEstIgnoreSansBloquer() {
        controller.startChapter(chapterWith(qcm, code, trous));
        assertEquals(2, controller.getTotal());

        controller.next();
        assertSame(trous, controller.getCurrentExercise());
    }

    @Test
    void finDeChapitrePrevientLaFenetre() {
        controller.startChapter(chapterWith(qcm));
        assertFalse(finished);

        controller.submit("1");
        controller.next();

        assertTrue(finished);
        assertTrue(controller.isFinished());
        assertNull(controller.getCurrentExercise());
        assertEquals(1, controller.getCorrectCount());
    }

    @Test
    void chapitreSansExerciceAffichableSeTermineToutDeSuite() {
        controller.startChapter(chapterWith(code));
        assertTrue(finished);
        assertEquals(0, controller.getTotal());
    }

    @Test
    void compteLesBonnesReponses() {
        controller.startChapter(chapterWith(qcm, trous));
        Feedback fb1 = controller.submit("0");   // mauvais choix
        controller.next();
        Feedback fb2 = controller.submit("ok");  // bonne reponse

        assertFalse(fb1.correct());
        assertTrue(fb2.correct());
        assertEquals(1, controller.getCorrectCount());
    }

    @Test
    void recordPourLesExercicesDeCode() {
        controller.registerView(ExerciseType.WRITE_CODE, mcqView);
        controller.startChapter(chapterWith(code));
        controller.record(new Feedback(true, "Bonne reponse", ""));
        assertEquals(1, controller.getCorrectCount());
    }

    /** Faux service qui retient chaque enregistrement. */
    static class RecordingProgress extends NoProgress {
        final List<String> records = new ArrayList<>();
        @Override
        public void record(String u, String c, String e, boolean ok) {
            records.add(u + "/" + c + "/" + e + "/" + ok);
        }
    }

    @Test
    void progressionEnregistreePourChaqueExerciceSiConnecte() {
        RecordingProgress progress = new RecordingProgress();
        ExerciseController ctrl = new ExerciseController(progress);
        ctrl.registerView(ExerciseType.MCQ, mcqView);
        ctrl.registerView(ExerciseType.FILL_BLANK, fillView);

        User user = new User("u1", "ismail", "hash", "sel");
        Session.get().setCurrentUser(user);
        try {
            ctrl.startChapter(chapterWith(qcm, trous));
            ctrl.submit("1");      // bon
            ctrl.next();
            ctrl.submit("faux");   // mauvais

            assertEquals(List.of(
                    "u1/null/q1/true",
                    "u1/null/t1/false"), progress.records);
        } finally {
            Session.get().logout();   // ne pas polluer les autres tests
        }
    }

    @Test
    void progressionPasEnregistreeSiPersonneNestConnecte() {
        RecordingProgress progress = new RecordingProgress();
        ExerciseController ctrl = new ExerciseController(progress);
        ctrl.registerView(ExerciseType.MCQ, mcqView);
        Session.get().logout();

        ctrl.startChapter(chapterWith(qcm));
        ctrl.submit("1");

        assertTrue(progress.records.isEmpty());
    }

    @Test
    void submitApresLaFinEstRefuse() {
        controller.startChapter(chapterWith(qcm));
        controller.submit("1");
        controller.next();
        assertThrows(IllegalStateException.class, () -> controller.submit("1"));
    }
}
