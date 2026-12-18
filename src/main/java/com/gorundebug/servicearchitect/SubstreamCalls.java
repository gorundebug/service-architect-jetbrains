package com.gorundebug.servicearchitect;

import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.List;

/** Analyzes saved code against a specific model snapshot. */
final class SubstreamCalls {
    interface Invoker { JsonObject run(Path root, List<String> args) throws Exception; }

    private static JsonObject failure(JsonObject snapshot, String error) {
        JsonObject result = new JsonObject();
        result.add("revision", snapshot.get("revision"));
        result.addProperty("status", "failed");
        result.addProperty("message", error);
        return result;
    }

    static JsonObject analyze(Path root, String output, JsonObject snapshot, boolean unsaved, Invoker invoke) {
        if (unsaved) return failure(snapshot, "Save source changes before analyzing SubStream calls");
        try {
            String directory = output.isBlank() ? snapshot.get("generationOutputDirectory").getAsString() : output;
            JsonObject result = invoke.run(root, List.of("ide-substream-calls", "--project", root.toString(),
                "--revision", snapshot.get("revision").getAsString(), "--output-dir", directory));
            if (!snapshot.get("revision").equals(result.get("revision"))) {
                return failure(snapshot, "Python model changed; refresh the graph before analyzing calls");
            }
            return result;
        } catch (Exception error) {
            return failure(snapshot, error.getMessage());
        }
    }
}
