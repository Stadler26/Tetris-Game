package tetris.view;

import tetris.model.GameSettings;
import tetris.model.PlayerType;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.function.Consumer;

public class ConfigurationScreen extends Screen {
    private final GameSettings settings;

    public ConfigurationScreen(Stage stage) {
        this(stage, GameSettings.getInstance());
    }

    ConfigurationScreen(Stage stage, GameSettings settings) {
        super(stage);
        this.settings = settings;
    }

    @Override
    protected boolean showBackButton() {
        return true;
    }

    @Override
    protected Parent buildContent() {
        Label title = new Label("Configuration");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(22);
        form.setAlignment(Pos.CENTER);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(165);

        ColumnConstraints controlColumn = new ColumnConstraints();
        controlColumn.setHgrow(Priority.ALWAYS);
        controlColumn.setMinWidth(260);

        ColumnConstraints valueColumn = new ColumnConstraints();
        valueColumn.setMinWidth(45);
        valueColumn.setHalignment(HPos.LEFT);

        form.getColumnConstraints().addAll(
                labelColumn,
                controlColumn,
                valueColumn
        );

        Slider widthSlider = createIntegerSlider(5, 15, settings.getFieldWidth());
        Label widthValue = new Label(String.valueOf(settings.getFieldWidth()));
        widthSlider.valueProperty().addListener((_, _, newValue) -> {
            settings.setFieldWidth(newValue.intValue());
            widthValue.setText(String.valueOf(settings.getFieldWidth()));
        });

        Slider heightSlider = createIntegerSlider(15, 30, settings.getFieldHeight());
        Label heightValue = new Label(String.valueOf(settings.getFieldHeight()));
        heightSlider.valueProperty().addListener((_, _, newValue) -> {
            settings.setFieldHeight(newValue.intValue());
            heightValue.setText(String.valueOf(settings.getFieldHeight()));
        });

        Slider levelSlider = createIntegerSlider(1, 10, settings.getGameLevel());
        Label levelValue = new Label(String.valueOf(settings.getGameLevel()));
        levelSlider.valueProperty().addListener((_, _, newValue) -> {
            settings.setGameLevel(newValue.intValue());
            levelValue.setText(String.valueOf(settings.getGameLevel()));
        });

        addFormRow(form, 0, "Field Width (No of cells):", widthSlider, widthValue);
        addFormRow(form, 1, "Field Height (No of cells):", heightSlider, heightValue);
        addFormRow(form, 2, "Game Level:", levelSlider, levelValue);

        addToggleRow(form, 3, "Music (On/Off):", settings.isMusicOn(), value -> {
            settings.setMusicOn(value);
            AudioManager.getInstance().updateMusicState();
        });
        addToggleRow(form, 4, "Sound Effect (On/Off):", settings.isSoundEffectsOn(), settings::setSoundEffectsOn);
        CheckBox extendMode = addToggleRow(
                form,
                5,
                "Extend Mode (On/Off):",
                settings.isExtendModeOn(),
                settings::setExtendModeOn
        );
        addPlayerTypeRow(
                form,
                6,
                "Player One Type:",
                settings.getPlayerOneType(),
                settings::setPlayerOneType
        );
        HBox playerTwoTypes = addPlayerTypeRow(
                form,
                7,
                "Player Two Type:",
                settings.getPlayerTwoType(),
                settings::setPlayerTwoType
        );
        playerTwoTypes.disableProperty().bind(extendMode.selectedProperty().not());

        VBox content = new VBox(20, title, form);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(18, 28, 8, 28));
        return content;
    }

    private Slider createIntegerSlider(double minimum, double maximum, double value) {
        Slider slider = new Slider(minimum, maximum, value);
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.setMaxWidth(Double.MAX_VALUE);

        slider.setLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Double number) {
                return String.valueOf(number.intValue());
            }

            @Override
            public Double fromString(String text) {
                return Double.valueOf(text);
            }
        });

        return slider;
    }

    private void addFormRow(
            GridPane form,
            int row,
            String labelText,
            Parent control,
            Label valueLabel
    ) {
        Label label = new Label(labelText);
        label.setFont(Font.font("System", FontWeight.BOLD, 12));

        form.add(label, 0, row);
        form.add(control, 1, row);
        form.add(valueLabel, 2, row);
    }

    private Label createStatusLabel(boolean selected) {
        Label status = new Label();
        updateStatusLabel(status, selected);
        return status;
    }

    private void updateStatusLabel(Label status, boolean selected) {
        status.setText(selected ? "On" : "Off");
    }

    private CheckBox addToggleRow(
            GridPane form,
            int row,
            String labelText,
            boolean initialValue,
            Consumer<Boolean> updateValue
    ) {
        CheckBox checkBox = new CheckBox();
        checkBox.setSelected(initialValue);

        Label status = createStatusLabel(initialValue);
        checkBox.selectedProperty().addListener((_, _, selected) -> {
            updateValue.accept(selected);
            updateStatusLabel(status, selected);
        });

        addFormRow(form, row, labelText, checkBox, status);
        return checkBox;
    }

    private HBox addPlayerTypeRow(
            GridPane form,
            int row,
            String labelText,
            PlayerType initialValue,
            Consumer<PlayerType> updateValue
    ) {
        Label label = new Label(labelText);
        label.setFont(Font.font("System", FontWeight.BOLD, 12));

        ToggleGroup group = new ToggleGroup();
        HBox choices = new HBox(14);
        choices.setAlignment(Pos.CENTER_LEFT);

        for (PlayerType playerType : PlayerType.values()) {
            RadioButton option = new RadioButton(playerType.displayName());
            option.setToggleGroup(group);
            option.setUserData(playerType);
            option.setSelected(playerType == initialValue);
            choices.getChildren().add(option);
        }

        group.selectedToggleProperty().addListener((_, _, selected) -> {
            if (selected != null) {
                updateValue.accept((PlayerType) selected.getUserData());
            }
        });

        form.add(label, 0, row);
        form.add(choices, 1, row, 2, 1);
        return choices;
    }
}
