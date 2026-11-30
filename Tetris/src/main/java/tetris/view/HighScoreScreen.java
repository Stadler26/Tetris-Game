package tetris.view;

import tetris.model.HighScoreEntry;
import tetris.model.HighScoreRepository;
import tetris.TetrisApplication;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class HighScoreScreen extends Screen {
    private final HighScoreRepository scores;

    public HighScoreScreen(Stage stage) {
        this(stage, TetrisApplication.getHighScoreRepository());
    }

    HighScoreScreen(Stage stage, HighScoreRepository scores) {
        super(stage);
        this.scores = scores;
    }

    @Override
    protected boolean showBackButton() {
        return true;
    }

    @Override
    protected Parent buildContent() {
        Label title = new Label("High Score");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(0, 8, 0, 8));
        grid.setAlignment(Pos.CENTER);

        for (double width : new double[] {10, 25, 15, 50}) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            column.setHalignment(HPos.CENTER);
            grid.getColumnConstraints().add(column);
        }
        for (int row = 0; row <= 10; row++) {
            RowConstraints constraints = new RowConstraints();
            constraints.setPercentHeight(100.0 / 11);
            grid.getRowConstraints().add(constraints);
        }

        String[] headings = {"#", "Name", "Score", "Config"};
        for (int column = 0; column < headings.length; column++) {
            Label heading = new Label(headings[column]);
            heading.setFont(Font.font("System", FontWeight.BOLD, 13));
            grid.add(heading, column, 0);
        }

        var topScores = scores.findTopScores();
        for (int row = 1; row <= 10; row++) {
            HighScoreEntry entry = row <= topScores.size() ? topScores.get(row - 1) : null;
            Label rank = new Label("(" + row + ")");
            rank.setFont(Font.font("System", FontWeight.BOLD, 13));
            Label name = new Label(entry == null ? "---" : entry.name());
            name.setMaxWidth(Double.MAX_VALUE);
            name.setAlignment(Pos.CENTER);
            grid.add(rank, 0, row);
            grid.add(name, 1, row);
            grid.add(new Label(entry == null ? "0" : String.valueOf(entry.score())), 2, row);
            Label configuration = new Label(entry == null ? "---" : entry.configuration());
            configuration.setWrapText(true);
            configuration.setMaxWidth(Double.MAX_VALUE);
            configuration.setAlignment(Pos.CENTER);
            grid.add(configuration, 3, row);
        }

        Button clearButton = new Button("Clear High Score");
        clearButton.getStyleClass().add("game-button");
        clearButton.setOnAction(event -> {
            scores.clearScores();
            show();
        });

        BorderPane header = new BorderPane();
        header.setCenter(title);
        header.setRight(clearButton);
        BorderPane.setAlignment(clearButton, Pos.CENTER_RIGHT);

        VBox content = new VBox(12, header, grid);
        content.setPadding(new Insets(12, 12, 0, 12));
        content.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(grid, Priority.ALWAYS);
        return content;
    }
}
