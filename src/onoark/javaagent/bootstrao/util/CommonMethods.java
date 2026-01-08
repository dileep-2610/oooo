package onoark.javaagent.bootstrao.util;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CommonMethods {

    public static Field getFieldRecursively(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    public static String getGitProjectRoot() {
        List<String> command = Arrays.asList(
                "git", "rev-parse", "--show-toplevel"
        );

        Process process = null;

        try {
            process = new ProcessBuilder(command)
                    .redirectErrorStream(false)
                    .start();

            String output;
            String errorOutput;

            try (BufferedReader out =
                         new BufferedReader(new InputStreamReader(
                                 process.getInputStream(), StandardCharsets.UTF_8));
                 BufferedReader err =
                         new BufferedReader(new InputStreamReader(
                                 process.getErrorStream(), StandardCharsets.UTF_8))) {

                output = out.readLine();
                errorOutput = err.readLine();
            }

            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException(
                        "Git command timed out: " + String.join(" ", command));
            }

            if (process.exitValue() == 0 && output != null && !output.isBlank()) {
                return output.trim();
            }

            StringBuilder message = new StringBuilder()
                    .append("Git command '")
                    .append(String.join(" ", command))
                    .append("' failed with exit code ")
                    .append(process.exitValue());

            if (errorOutput != null && !errorOutput.isBlank()) {
                message.append("\nError output:\n").append(errorOutput);
            }

            if (output != null && !output.isBlank()) {
                message.append("\nStandard output:\n").append(output);
            }

            throw new RuntimeException(message.toString());

        } catch (Exception e) {
            System.err.println(
                    "[Ono Agent] Couldn't get git project root, code coverage features are disabled");
            StringConstantsUtils.IS_JACOCO_ENABLED = false;
            return null;

        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}

