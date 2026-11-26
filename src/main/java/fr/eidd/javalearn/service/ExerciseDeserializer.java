package fr.eidd.javalearn.service;

import java.lang.reflect.Type;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.exercise.FillBlankExercise;
import fr.eidd.javalearn.model.exercise.FixBugExercise;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.model.exercise.WriteCodeExercise;

/**
 * Pattern Factory (P1) : Gson ne sait pas instancier la classe abstraite Exercise.
 * On lit le champ "type" et on cree la bonne sous-classe.
 */
public class ExerciseDeserializer implements JsonDeserializer<Exercise> {

    @Override
    public Exercise deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        JsonObject obj = json.getAsJsonObject();
        if (!obj.has("type")) {
            throw new JsonParseException("Exercice sans champ type : " + obj);
        }
        ExerciseType type;
        try {
            type = ExerciseType.valueOf(obj.get("type").getAsString());
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Type d'exercice inconnu : " + obj.get("type"), e);
        }
        Class<? extends Exercise> target = switch (type) {
            case MCQ -> McqExercise.class;
            case FILL_BLANK -> FillBlankExercise.class;
            case FIX_BUG -> FixBugExercise.class;
            case WRITE_CODE -> WriteCodeExercise.class;
        };
        return context.deserialize(obj, target);
    }
}
