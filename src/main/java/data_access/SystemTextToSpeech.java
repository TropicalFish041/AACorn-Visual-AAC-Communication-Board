package data_access;

import use_case.speak_message.SpeechException;
import use_case.speak_message.TextToSpeechInterface;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Speaks text using the speech tool that comes with the operating system:
 * Windows (System.Speech through PowerShell), macOS ({@code say}) or
 * Linux ({@code espeak-ng} / {@code espeak}). Needs no extra libraries.
 */
public final class SystemTextToSpeech implements TextToSpeechInterface {

    /** How long to wait for the speech command to finish. */
    static final long TIMEOUT_SECONDS = 30;

    /**
     * Reads the message as Base64 (plain ASCII, so no console-encoding
     * problems), then speaks it.
     */
    static final String WINDOWS_SCRIPT =
            "$b = [Console]::In.ReadToEnd(); "
                    + "$t = [System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($b.Trim())); "
                    + "Add-Type -AssemblyName System.Speech; "
                    + "$s = New-Object System.Speech.Synthesis.SpeechSynthesizer; "
                    + "$s.Speak($t)";

    /** The operating system name, such as "Windows 11". */
    private final String osName;
    /** Runs the speech command. */
    private final CommandRunner runner;

    /**
     * Creates a speaker that uses the current operating system's speech tool.
     */
    public SystemTextToSpeech() {
        this(System.getProperty("os.name", ""), SystemTextToSpeech::runProcess);
    }

    /**
     * Creates a speaker for a given operating system and command runner, so
     * tests can run without making any sound.
     *
     * @param osName the operating system name, such as "Windows 11"
     * @param runner runs the speech command
     */
    SystemTextToSpeech(String osName, CommandRunner runner) {
        this.osName = Objects.requireNonNull(
            osName, "osName cannot be null");
        this.runner = Objects.requireNonNull(
            runner, "runner cannot be null");
    }

    @Override
    public void speak(String text) throws SpeechException {
        if (text == null || text.isBlank()) {
            throw new SpeechException("There is no text to speak.", null);
        }

        List<List<String>> candidates = commandsFor(osName.toLowerCase(Locale.ROOT));
        if (candidates.isEmpty()) {
            throw new SpeechException(
                "Text-to-speech is not supported on " + osName + ".",
                null);
        }

        Exception lastFailure = null;
        for (List<String> command : candidates) {
            String input = isPowerShell(command)
                    ? Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8))
                    : text;
            try {
                int exitCode = runner.run(command, input);
                if (exitCode == 0) {
                    return;
                }
                lastFailure = new IOException(command.get(0) + " exited with code " + exitCode);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new SpeechException("Speaking was interrupted.", exception);
            } catch (IOException exception) {
                // Tool not installed: try the next one.
                lastFailure = exception;
            }
        }
        throw new SpeechException("Could not use the system text-to-speech.", lastFailure);
    }

    private static boolean isPowerShell(List<String> command) {
        return command.get(0).equals("powershell");
    }

    private static List<List<String>> commandsFor(String os) {
        List<List<String>> commands = new ArrayList<>();
        if (os.contains("win")) {
            commands.add(List.of("powershell", "-NoProfile", "-NonInteractive",
                    "-Command", WINDOWS_SCRIPT));
        } else if (os.contains("mac")) {
            commands.add(List.of("say"));
        } else if (os.contains("nux") || os.contains("nix")) {
            commands.add(List.of("espeak-ng", "--stdin"));
            commands.add(List.of("espeak", "--stdin"));
        }
        return commands;
    }

    private static int runProcess(List<String> command, String input)
            throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        Process process = builder.start();
        try (OutputStream stdin = process.getOutputStream()) {
            stdin.write(input.getBytes(StandardCharsets.UTF_8));
        }
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            return -1;
        }
        return process.exitValue();
    }

    /** Runs a command, feeds it the given standard input, and returns its
     * exit code.
     */
    @FunctionalInterface
    interface CommandRunner {

        /**
         * Runs the command.
         *
         * @param command the command and its arguments
         * @param standardInput the text sent to the command's standard input
         * @return the exit code of the command
         * @throws IOException if the command could not be started
         * @throws InterruptedException if the wait was interrupted
         */
        int run(List<String> command, String standardInput)
            throws IOException, InterruptedException;
    }
}
