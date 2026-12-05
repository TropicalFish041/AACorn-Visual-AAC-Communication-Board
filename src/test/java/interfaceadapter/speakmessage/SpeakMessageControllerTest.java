package interfaceadapter.speakmessage;

import org.junit.jupiter.api.Test;
import usecase.speakmessage.SpeakMessageInputBoundary;
import usecase.speakmessage.SpeakMessageInputBoundary.CoreAction;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpeakMessageControllerTest {

    private static final class RecordingInteractor
            implements SpeakMessageInputBoundary {

        private int calls;
        private final List<CoreAction> actions = new ArrayList<>();

        @Override
        public void speak() {
            calls++;
        }

        @Override
        public void speakCore(CoreAction action) {
            actions.add(action);
        }
    }

    @Test
    void speakRunsTheUseCaseOnTheWorkerNotTheCallingThread() {
        RecordingInteractor interactor = new RecordingInteractor();
        List<Runnable> queued = new ArrayList<>();

        SpeakMessageController controller =
                new SpeakMessageController(interactor, queued::add);

        controller.speak();

        assertEquals(0, interactor.calls);
        assertEquals(1, queued.size());

        queued.get(0).run();

        assertEquals(1, interactor.calls);
    }

    @Test
    void coreActionRunsOnTheWorker() {
        RecordingInteractor interactor = new RecordingInteractor();
        List<Runnable> queued = new ArrayList<>();

        SpeakMessageController controller =
                new SpeakMessageController(interactor, queued::add);

        controller.speakCore(CoreAction.HELP);

        assertEquals(0, interactor.actions.size());
        assertEquals(1, queued.size());

        queued.get(0).run();

        assertEquals(List.of(CoreAction.HELP), interactor.actions);
    }
}