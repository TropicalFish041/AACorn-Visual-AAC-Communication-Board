package dataaccess;

import org.junit.jupiter.api.Test;
import usecase.speakmessage.SpeechException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemTextToSpeechTest {

    private final List<List<String>> commands = new ArrayList<>();
    private final List<String> inputs = new ArrayList<>();

    @Test
    void windowsUsesPowerShellAndSendsTheTextAsBase64OnStandardInput() throws Exception {
        SystemTextToSpeech speech = new SystemTextToSpeech("Windows 11", (command, input) -> {
            commands.add(command);
            inputs.add(input);
            return 0;
        });

        speech.speak("I want water.");

        assertEquals("powershell", commands.get(0).get(0));
        String decoded = new String(Base64.getDecoder().decode(inputs.get(0)), StandardCharsets.UTF_8);
        assertEquals("I want water.", decoded);
    }

    @Test
    void textIsNeverPlacedInTheCommandLine() throws Exception {
        String hostile = "\"; calc.exe; \"";
        for (String os : new String[]{"Windows 11", "Mac OS X", "Linux"}) {
            commands.clear();
            SystemTextToSpeech speech = new SystemTextToSpeech(os, (command, input) -> {
                commands.add(command);
                return 0;
            });

            speech.speak(hostile);

            for (String argument : commands.get(0)) {
                assertFalse(argument.contains("calc.exe"));
            }
        }
    }

    @Test
    void macUsesSayWithTheTextOnStandardInput() throws Exception {
        SystemTextToSpeech speech = new SystemTextToSpeech("Mac OS X", (command, input) -> {
            commands.add(command);
            inputs.add(input);
            return 0;
        });

        speech.speak("I want to play.");

        assertEquals(List.of("say"), commands.get(0));
        assertEquals("I want to play.", inputs.get(0));
    }

    @Test
    void linuxFallsBackToEspeakWhenEspeakNgIsNotInstalled() throws Exception {
        SystemTextToSpeech speech = new SystemTextToSpeech("Linux", (command, input) -> {
            commands.add(command);
            if (command.get(0).equals("espeak-ng")) {
                throw new IOException("not installed");
            }
            return 0;
        });

        speech.speak("I want water.");

        assertEquals(2, commands.size());
        assertEquals("espeak-ng", commands.get(0).get(0));
        assertEquals("espeak", commands.get(1).get(0));
    }

    @Test
    void failsWhenTheSpeechToolReportsAnError() {
        SystemTextToSpeech speech = new SystemTextToSpeech("Mac OS X", (command, input) -> 1);

        assertThrows(SpeechException.class, () -> speech.speak("I want water."));
    }

    @Test
    void failsWhenNoSpeechToolIsInstalled() {
        SystemTextToSpeech speech = new SystemTextToSpeech("Linux", (command, input) -> {
            throw new IOException("not installed");
        });

        assertThrows(SpeechException.class, () -> speech.speak("I want water."));
    }

    @Test
    void failsOnAnUnsupportedOperatingSystem() {
        SystemTextToSpeech speech = new SystemTextToSpeech("Plan 9", (command, input) -> 0);

        assertThrows(SpeechException.class, () -> speech.speak("I want water."));
    }

    @Test
    void rejectsBlankText() {
        SystemTextToSpeech speech = new SystemTextToSpeech("Windows 11", (command, input) -> {
            commands.add(command);
            return 0;
        });

        assertThrows(SpeechException.class, () -> speech.speak("   "));
        assertTrue(commands.isEmpty());
    }

    @Test
    void interruptionIsReportedAndTheInterruptFlagIsKept() {
        SystemTextToSpeech speech = new SystemTextToSpeech("Mac OS X", (command, input) -> {
            throw new InterruptedException("stop");
        });

        assertThrows(SpeechException.class, () -> speech.speak("I want water."));
        assertTrue(Thread.interrupted());
    }
}
