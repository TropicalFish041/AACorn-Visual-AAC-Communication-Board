package view;

import interface_adapter.communicate_request.CommunicateRequestController;
import interface_adapter.communicate_request.CommunicateRequestState;
import interface_adapter.communicate_request.CommunicateRequestViewModel;
import interface_adapter.speak_message.SpeakMessageController;
import interface_adapter.speak_message.SpeakMessageViewModel;
import use_case.speak_message.SpeakMessageInputBoundary.CoreAction;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.Component;
import java.awt.Font;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Child-facing communication board. */
public class MainBoardPanel extends JPanel {
    private final Navigator navigator;
    private final CommunicateRequestController controller;
    private final CommunicateRequestViewModel viewModel;
    private final SpeakMessageController speechController;
    private final SpeakMessageViewModel speechViewModel;
    private final JButton caregiverButton = new JButton();
    private final List<JButton> coreButtons = new ArrayList<>();

    private boolean speaking;
    private String coreMessage;
    private final JTextField messageBar = new JTextField();
    private final JLabel status = new JLabel(" ");
    private final JPanel pictogramGrid = new JPanel(new GridLayout(2, 3, 8, 8));
    private final JPanel linkedGrid = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JPanel linkedArea = new JPanel(new BorderLayout(8, 8));
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");
    private final JButton speakButton = new JButton("Speak");
    private final PictogramIconLoader icons = new PictogramIconLoader();

    private List<CommunicateRequestState.PictogramItem> displayedItems;

    private List<CommunicateRequestState.PictogramItem> displayedLinks = List.of();

    public MainBoardPanel(
            Navigator navigator,
            CommunicateRequestController controller,
            CommunicateRequestViewModel viewModel,
            SpeakMessageController speechController,
            SpeakMessageViewModel speechViewModel) {

        this.navigator = navigator;
        this.controller = controller;
        this.viewModel = viewModel;
        this.speechController = speechController;
        this.speechViewModel = speechViewModel;

        buildUi();

        viewModel.addPropertyChangeListener(
                event -> render(viewModel.getState()));

        speechViewModel.addPropertyChangeListener(
                event -> finishSpeech());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                displayedItems = null;
                controller.loadBoard();
            }
        });

        controller.loadBoard();
    }

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCentrePanel(), BorderLayout.CENTER);
        add(buildCoreMessagePanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopPanel() {
        ImageIcon icon = Icons.acorn(40);
        caregiverButton.setIcon(icon);
        caregiverButton.setName("caregiver");
        if (icon == null) {
            caregiverButton.setText("Caregiver");
        }
        caregiverButton.getAccessibleContext().setAccessibleName("Caregiver mode");
        caregiverButton.addActionListener(event -> {
            controller.clearDraft();
            navigator.show(ScreenNames.PIN);
        });
        JPanel top = new JPanel(new BorderLayout());
        top.add(caregiverButton, BorderLayout.EAST);
        return top;
    }

    private JPanel buildCentrePanel() {
        messageBar.setName("messagePreview");
        messageBar.setEditable(false);
        messageBar.setFont(messageBar.getFont().deriveFont(20f));
        status.setName("requestStatus");
        JPanel messageBlock = new JPanel(new BorderLayout(8, 8));
        messageBlock.add(new JLabel("My message"), BorderLayout.NORTH);
        messageBlock.add(messageBar, BorderLayout.CENTER);
        messageBlock.add(status, BorderLayout.SOUTH);
        JPanel editButtons = new JPanel(new GridLayout(1, 2, 8, 8));
        deleteButton.addActionListener(event -> controller.removeLastSelection());
        clearButton.addActionListener(event -> controller.clearDraft());
        editButtons.add(deleteButton);
        editButtons.add(clearButton);
        JPanel messageArea = new JPanel(new BorderLayout(8, 8));
        messageArea.add(messageBlock, BorderLayout.CENTER);
        messageArea.add(editButtons, BorderLayout.SOUTH);
        // UC3 owns speech and recording; this listener remains its integration point.
        speakButton.addActionListener(event ->
                startSpeech(speechController::speak, null));
        JPanel centre = new JPanel(new BorderLayout(8, 8));
        centre.add(messageArea, BorderLayout.NORTH);
        linkedArea.add(new JLabel("Linked words"), BorderLayout.NORTH);
        linkedArea.add(linkedGrid, BorderLayout.CENTER);
        linkedArea.setVisible(false);
        JPanel choiceArea = new JPanel(new BorderLayout(8, 8));
        choiceArea.add(pictogramGrid, BorderLayout.CENTER);
        choiceArea.add(linkedArea, BorderLayout.SOUTH);
        centre.add(choiceArea, BorderLayout.CENTER);
        centre.add(speakButton, BorderLayout.SOUTH);
        return centre;
    }

    private JPanel buildCoreMessagePanel() {
        JPanel bottom = new JPanel(new GridLayout(1, 3, 8, 8));

        for (CoreAction action : CoreAction.values()) {
            JButton button = new JButton(action.getLabel());

            button.setName("core-" + action.name());
            button.setFont(button.getFont().deriveFont(Font.BOLD, 22f));
            button.setPreferredSize(new Dimension(0, 72));

            button.getAccessibleContext().setAccessibleName(
                    action.getText());

            button.addActionListener(event ->
                    startSpeech(
                            () -> speechController.speakCore(action),
                            action.getText()));

            coreButtons.add(button);
            bottom.add(button);
        }

        return bottom;
    }

    private void startSpeech(Runnable command, String text) {
        if (speaking) {
            return;
        }
        speaking = true;
        coreMessage = text;
        if (coreMessage != null) {
            messageBar.setText(coreMessage);
        }
        status.setText(" ");
        updateControls(viewModel.getState());
        command.run();
    }

    private void finishSpeech() {
        String completedCoreMessage = coreMessage;
        speaking = false;
        coreMessage = null;
        controller.loadBoard();
        if (completedCoreMessage != null && !viewModel.getState().hasSelection()) {
            messageBar.setText(completedCoreMessage);
        }
        String error = speechViewModel.getState().getErrorMessage();
        status.setText(error != null ? error : " ");
    }

    private void updateControls(CommunicateRequestState state) {
        boolean editable = !speaking;

        caregiverButton.setEnabled(editable);

        deleteButton.setEnabled(editable && state.hasSelection());
        clearButton.setEnabled(editable && state.hasSelection());
        speakButton.setEnabled(editable && state.hasSelection());

        for (JButton button : coreButtons) {
            button.setEnabled(editable);
        }

        for (Component component : pictogramGrid.getComponents()) {
            component.setEnabled(editable);
        }
        for (Component component : linkedGrid.getComponents()) {
            component.setEnabled(editable);
        }
    }

    private void render(CommunicateRequestState state) {
        messageBar.setText(coreMessage != null ? coreMessage : state.getPreviewText());
        String error = state.getErrorMessage();
        status.setText(error != null ? error : state.getPictograms().isEmpty()
                ? "No pictograms available." : " ");
        if (!sameItems(displayedItems, state.getPictograms())) {
            displayedItems = new ArrayList<>(state.getPictograms());
            renderPictograms(pictogramGrid, displayedItems, "pictogram-", controller::selectPictogram);
        }
        if (!sameItems(displayedLinks, state.getLinkedThings())) {
            displayedLinks = state.getLinkedThings();
            renderPictograms(linkedGrid, displayedLinks, "linked-", controller::selectLinkedThing);
            linkedArea.setVisible(!displayedLinks.isEmpty());
        }
        updateControls(state);
    }

    private void renderPictograms(JPanel grid, List<CommunicateRequestState.PictogramItem> items,
                                  String namePrefix, IntConsumer select) {
        grid.removeAll();
        for (CommunicateRequestState.PictogramItem item : items) {
            JButton button = new JButton(item.getLabel());
            button.setName(namePrefix + item.getId());
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.addActionListener(event -> select.accept(item.getId()));
            icons.load(item.getImageLocation(), button);
            grid.add(button);
        }
        grid.revalidate();
        grid.repaint();
    }

    private static boolean sameItems(List<CommunicateRequestState.PictogramItem> previous,
                                     List<CommunicateRequestState.PictogramItem> next) {
        if (previous == null || previous.size() != next.size()) {
            return false;
        }
        for (int i = 0; i < next.size(); i++) {
            CommunicateRequestState.PictogramItem first = previous.get(i);
            CommunicateRequestState.PictogramItem second = next.get(i);
            if (first.getId() != second.getId() || !first.getLabel().equals(second.getLabel())
                    || !first.getImageLocation().equals(second.getImageLocation())) {
                return false;
            }
        }
        return true;
    }
}
