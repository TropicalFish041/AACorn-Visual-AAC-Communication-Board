package app;

import data_access.ArasaacDataAccessObject;
import data_access.JsonProfileDataAccessObject;
import data_access.StarterThingsDataAccessObject;
import data_access.SystemTextToSpeech;
import entity.ChildProfile;
import entity.CommunicationBoard;
import entity.CommunicationDraft;
import entity.Pictogram;
import entity.WordType;
import interface_adapter.communicate_request.CommunicateRequestController;
import interface_adapter.communicate_request.CommunicateRequestPresenter;
import interface_adapter.communicate_request.CommunicateRequestViewModel;
import interface_adapter.customize_board.CustomizeBoardController;
import interface_adapter.customize_board.CustomizeBoardPresenter;
import interface_adapter.customize_board.CustomizeBoardViewModel;
import interface_adapter.suggest_things.SuggestThingsController;
import interface_adapter.suggest_things.SuggestThingsPresenter;
import interface_adapter.suggest_things.SuggestThingsViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import interface_adapter.view_history.ViewHistoryViewModel;
import interface_adapter.caregiver_pin.PinController;
import interface_adapter.caregiver_pin.PinPresenter;
import interface_adapter.caregiver_pin.PinViewModel;
import interface_adapter.speak_message.SpeakMessageController;
import interface_adapter.speak_message.SpeakMessagePresenter;
import interface_adapter.speak_message.SpeakMessageViewModel;
import use_case.caregiver_pin.PinInteractor;
import use_case.communicate_request.CommunicateRequestInteractor;
import use_case.customize_board.CustomizeBoardInteractor;
import use_case.customize_board.PictogramSearchException;
import use_case.suggest_things.SuggestThingsInteractor;
import use_case.view_history.ViewHistoryInteractor;
import use_case.speak_message.SpeakMessageInteractor;
import view.*;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Builds the application and connects dependencies. */
public class Main {

    public static void main(String[] args) {
        Path path = Path.of("data", "profile.json");
        ArasaacDataAccessObject arasaac = new ArasaacDataAccessObject();
        // Initial API requests run on worker threads, before Swing is constructed.
        // An existing profile always takes precedence; never replace a caregiver's edits.
        boolean firstRun = Files.notExists(path);
        ChildProfile initial = firstRun ? createSampleProfile(arasaac) : new ChildProfile();

        JsonProfileDataAccessObject dataAccess;
        try {
            dataAccess = new JsonProfileDataAccessObject(path, initial);
        } catch (IllegalStateException exception) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, exception.getMessage(),
                    "Could not load profile", JOptionPane.ERROR_MESSAGE));
            return;
        }

        // Persist a fully resolved starter board once, not on every launch.
        // If ARASAAC was unavailable, leave the temporary fallback unsaved.
        if (firstRun && Files.notExists(path)
                && initial.getBoard().getPictograms().stream().allMatch(tile -> tile.getId() > 0)) {
            try {
                dataAccess.saveBoard(initial.getBoard());
            } catch (UncheckedIOException exception) {
                System.err.println("Could not save starter board: " + exception.getMessage());
            }
        }

        SwingUtilities.invokeLater(() -> {
            CommunicationDraft draft = new CommunicationDraft("I want");
            AppFrame frame = new AppFrame();
            addCommunicateRequestUseCase(frame, dataAccess, draft);
            addViewHistoryUseCase(frame, dataAccess);
            addCustomizeBoardUseCase(frame, dataAccess, arasaac);
            addCaregiverPinUseCase(frame, dataAccess);
            frame.show(ScreenNames.MAIN);
            frame.setVisible(true);
        });
    }

    private static void addCommunicateRequestUseCase(
            AppFrame frame,
            JsonProfileDataAccessObject dataAccess,
            CommunicationDraft draft) {
        // UC1 - Build a Request
        CommunicateRequestViewModel viewModel = new CommunicateRequestViewModel();
        CommunicateRequestPresenter presenter = new CommunicateRequestPresenter(viewModel);
        CommunicateRequestInteractor interactor = new CommunicateRequestInteractor(dataAccess, presenter, draft);
        CommunicateRequestController controller = new CommunicateRequestController(interactor);
        // UC3 - Shared speech and recording
        SpeakMessageViewModel speechViewModel = new SpeakMessageViewModel();
        SpeakMessagePresenter speechPresenter = new SpeakMessagePresenter(speechViewModel, SwingUtilities::invokeLater);
        SpeakMessageInteractor speechInteractor = new SpeakMessageInteractor(dataAccess::saveMessage,
                new SystemTextToSpeech(), speechPresenter, draft);
        SpeakMessageController speechController = new SpeakMessageController(speechInteractor, command -> {
                            Thread worker = new Thread(command, "aacorn-speech");
                            worker.setDaemon(true);
                            worker.start();
                        });
        frame.addScreen(new MainBoardPanel(frame, controller, viewModel, speechController, speechViewModel), ScreenNames.MAIN);
    }

    private static void addViewHistoryUseCase(AppFrame frame, JsonProfileDataAccessObject dataAccess) {
        ViewHistoryViewModel viewModel = new ViewHistoryViewModel();
        ViewHistoryPresenter presenter = new ViewHistoryPresenter(viewModel);
        ViewHistoryInteractor interactor = new ViewHistoryInteractor(dataAccess, presenter);
        ViewHistoryController controller = new ViewHistoryController(interactor);
        frame.addScreen(new HistoryPanel(frame, controller, viewModel), ScreenNames.HISTORY);
    }

    private static void addCustomizeBoardUseCase(AppFrame frame, JsonProfileDataAccessObject dataAccess,
                                                 ArasaacDataAccessObject arasaac) {
        CustomizeBoardViewModel viewModel = new CustomizeBoardViewModel();
        CustomizeBoardPresenter presenter = new CustomizeBoardPresenter(viewModel, SwingUtilities::invokeLater);
        CustomizeBoardInteractor interactor = new CustomizeBoardInteractor(dataAccess, arasaac, presenter);
        CustomizeBoardController controller = new CustomizeBoardController(interactor);
        frame.addScreen(new CustomizeBoardPanel(frame, controller, viewModel,
                createSuggestionStrip(dataAccess, arasaac)), ScreenNames.CUSTOMIZE);
    }

    private static SuggestionsStrip createSuggestionStrip(JsonProfileDataAccessObject dataAccess,
                                                          ArasaacDataAccessObject arasaac){
        SuggestThingsViewModel viewModel = new SuggestThingsViewModel();
        SuggestThingsPresenter presenter = new SuggestThingsPresenter(viewModel);
        SuggestThingsInteractor interactor = new SuggestThingsInteractor(dataAccess,
                new StarterThingsDataAccessObject(arasaac), presenter);
        SuggestThingsController controller = new SuggestThingsController(interactor);
        return new SuggestionsStrip(controller, viewModel);
    }

    private static void addCaregiverPinUseCase(
            AppFrame frame,
            JsonProfileDataAccessObject dataAccess) {

        PinViewModel viewModel = new PinViewModel();

        PinPresenter presenter = new PinPresenter(viewModel);

        PinInteractor interactor =
                new PinInteractor(dataAccess, presenter);

        PinController controller =
                new PinController(interactor);

        frame.addScreen(
                new PinPanel(frame, controller, viewModel),
                ScreenNames.PIN);
    }

    /** Six starter tiles, with actual IDs and image URLs from ARASAAC. */
    private static ChildProfile createSampleProfile(ArasaacDataAccessObject arasaac) {
        String[] labels = {"water", "mom", "food", "play", "toilet", "sleep"};
        String[] queries = {"water", "mother", "food", "play", "toilet", "sleep"};
        WordType[] types = {WordType.THING, WordType.THING, WordType.THING,
                WordType.ACTION, WordType.THING, WordType.ACTION};
        ExecutorService workers = Executors.newFixedThreadPool(labels.length);
        CommunicationBoard board = new CommunicationBoard();
        try {
            List<CompletableFuture<List<Pictogram>>> lookups = new ArrayList<>();
            for (String query : queries) {
                lookups.add(CompletableFuture.supplyAsync(() -> searchStarter(arasaac, query), workers));
            }
            for (int i = 0; i < labels.length; i++) {
                // Keep board order and capacity. Do not substitute unrelated search results.
                Pictogram selected = null;
                for (Pictogram candidate : lookups.get(i).join()) {
                    String name = candidate.getLabel();
                    boolean matches = name.equalsIgnoreCase(queries[i])
                            || name.equalsIgnoreCase(labels[i])
                            || (types[i] == WordType.ACTION && name.equalsIgnoreCase("to " + queries[i]));
                    if (matches && !board.contains(candidate)) {
                        if (selected == null || candidate.getType() == types[i]) {
                            selected = candidate;
                        }
                        if (candidate.getType() == types[i]) {
                            break;
                        }
                    }
                }
                if (selected == null) {
                    // Text-only offline fallback; never use a fabricated ARASAAC image ID.
                    System.err.println("No matching ARASAAC starter pictogram for " + labels[i]);
                    board.addPictogram(new Pictogram(-i - 1, labels[i], labels[i] + ".png", types[i]));
                } else {
                    board.addPictogram(new Pictogram(selected.getId(), labels[i],
                            selected.getImageLocation(), types[i]));
                }
            }
        } finally {
            workers.shutdown();
        }

        return new ChildProfile(board, new ArrayList<>());
    }

    private static List<Pictogram> searchStarter(ArasaacDataAccessObject arasaac, String query) {
        try {
            return arasaac.searchPictograms(query);
        } catch (PictogramSearchException exception) {
            System.err.println("ARASAAC starter search failed for " + query + ": " + exception.getMessage());
            return List.of();
        }
    }
}
