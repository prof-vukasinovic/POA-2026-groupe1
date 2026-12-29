package fr.eidd.javalearn.service;

import java.lang.reflect.Type;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.exercise.FillBlankExercise;
import fr.eidd.javalearn.model.exercise.FixBugExercise;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.model.exercise.WriteCodeExercise;

/**
 * Pattern Factory (P1).
 * Gson ne sait pas creer un objet Exercise car la classe est abstraite.
 * On lit donc le champ "type" du JSON et on demande a Gson de creer
 * la bonne sous-classe.
 */
public class ExerciseDeserializer implements JsonDeserializer<Exercise> {

    @Override
    public Exercise deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        JsonObject obj = json.getAsJsonObject();

        // 1. Le champ "type" est obligatoire
        if (!obj.has("type") || obj.get("type").isJsonNull()) {
            throw new JsonParseException("Exercice sans champ type : " + obj);
        }
        String type = obj.get("type").getAsString();

        // 2. Selon le type, on cree la bonne sous-classe.
        //    McqExercise.class veut dire "la classe McqExercise" : c'est ce que
        //    Gson attend pour savoir quel objet fabriquer (comme gson.fromJson(json, Chapter.class)).
        switch (type) {
            case "MCQ":
                return context.deserialize(obj, McqExercise.class);
            case "FILL_BLANK":
                return context.deserialize(obj, FillBlankExercise.class);
            case "FIX_BUG":
                return context.deserialize(obj, FixBugExercise.class);
            case "WRITE_CODE":
                return context.deserialize(obj, WriteCodeExercise.class);
            default:
                throw new JsonParseException("Type d'exercice inconnu : " + type);
        }
    }
}
