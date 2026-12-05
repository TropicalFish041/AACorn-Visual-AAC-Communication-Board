package usecase.caregiverpin;

import dataaccess.JsonProfileDataAccessObject;
import entity.ChildProfile;
import entity.CommunicationBoard;
import entity.CommunicationMessage;
import entity.Pictogram;
import entity.WordType;
import interfaceadapter.caregiverpin.PinController;
import interfaceadapter.caregiverpin.PinPresenter;
import interfaceadapter.caregiverpin.PinViewModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PinIntegrationTest {

    @TempDir
    Path directory;

    private Path file;
    private JsonProfileDataAccessObject dataAccess;
    private PinController controller;
    private PinViewModel viewModel;

    @BeforeEach
    void setUp() {
        file = directory.resolve("data/profile.json");
        reopen();
    }

    private void reopen() {
        dataAccess = new JsonProfileDataAccessObject(
                file, new ChildProfile());

        viewModel = new PinViewModel();

        controller = new PinController(
                new PinInteractor(
                        dataAccess,
                        new PinPresenter(viewModel)));

        controller.open();
    }

    @Test
    void firstLoginRequiresSettingPin() {
        assertFalse(viewModel.getState().configured);
        assertFalse(viewModel.getState().authenticated);

        controller.submit("0123");

        assertEquals("0123", dataAccess.getPin());
        assertTrue(viewModel.getState().configured);
        assertTrue(viewModel.getState().authenticated);
    }

    @Test
    void invalidPinIsNotSaved() {
        for (String invalid : List.of(
                "", "123", "12345", "12ab", " 123")) {

            controller.submit(invalid);

            assertNull(dataAccess.getPin());
            assertFalse(viewModel.getState().authenticated);
        }

        assertFalse(Files.exists(file));
    }

    @Test
    void savedPinSurvivesRestart() {
        controller.submit("0123");

        reopen();

        assertTrue(viewModel.getState().configured);
        assertFalse(viewModel.getState().authenticated);

        controller.submit("9999");

        assertFalse(viewModel.getState().authenticated);

        controller.submit("0123");

        assertTrue(viewModel.getState().authenticated);
    }

    @Test
    void resetRequiresCorrectCurrentPin() {
        controller.submit("1234");
        controller.open();

        controller.reset("9999", "5678");

        assertEquals("1234", dataAccess.getPin());
        assertFalse(viewModel.getState().authenticated);
    }

    @Test
    void invalidNewPinDoesNotReplaceOldPin() {
        controller.submit("1234");
        controller.open();

        controller.reset("1234", "abc");

        assertEquals("1234", dataAccess.getPin());
        assertFalse(viewModel.getState().authenticated);
    }

    @Test
    void resetCannotBeUsedBeforeInitialSetup() {
        controller.reset("1234", "5678");

        assertNull(dataAccess.getPin());
        assertFalse(viewModel.getState().authenticated);
    }

    @Test
    void resetPersistsAndOldPinNoLongerWorks() {
        controller.submit("1234");
        controller.open();

        controller.reset("1234", "5678");

        assertTrue(viewModel.getState().authenticated);

        reopen();

        assertEquals("5678", dataAccess.getPin());

        controller.submit("1234");

        assertFalse(viewModel.getState().authenticated);

        controller.submit("5678");

        assertTrue(viewModel.getState().authenticated);
    }

    @Test
    void failedSaveDoesNotGrantAccess() throws IOException {
        Files.createFile(file.getParent());

        controller.submit("1234");

        assertNull(dataAccess.getPin());
        assertFalse(viewModel.getState().authenticated);
        assertTrue(viewModel.getState().message.contains(
                "Could not save"));
    }

    @Test
    void pinAndOtherProfileDataArePreserved() {
        Pictogram play = new Pictogram(
                10, "play", "play.png", WordType.ACTION);

        Pictogram ball = new Pictogram(
                20, "ball", "ball.png", WordType.THING);

        CommunicationBoard board = dataAccess.getBoard();
        board.addPictogram(play);

        var links = dataAccess.getLinks();
        links.link(play, ball);

        dataAccess.saveVocabulary(board, links);

        dataAccess.saveMessage(new CommunicationMessage(
                List.of(play, ball),
                "I want to play ball.",
                LocalDateTime.of(2026, 11, 26, 12, 0)));

        controller.submit("1234");

        reopen();

        assertEquals(List.of(play),
                dataAccess.getBoard().getPictograms());

        assertEquals(List.of(ball),
                dataAccess.getLinks().getThings(play));

        assertEquals(1, dataAccess.getHistory().size());

        controller.reset("1234", "5678");

        CommunicationBoard updated = dataAccess.getBoard();
        updated.addPictogram(ball);
        dataAccess.saveBoard(updated);

        reopen();

        assertEquals("5678", dataAccess.getPin());
        assertEquals(2, dataAccess.getBoard().size());
        assertEquals(List.of(ball),
                dataAccess.getLinks().getThings(play));
        assertEquals(1, dataAccess.getHistory().size());
    }
}
