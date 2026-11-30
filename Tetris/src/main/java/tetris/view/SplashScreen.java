package tetris.view;



import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Objects;

public class SplashScreen {
    private static final double WIDTH = AppConstants.SCREEN_WIDTH;
    private static final double HEIGHT = AppConstants.SCREEN_HEIGHT;

    private final Stage stage;

    public SplashScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setPrefSize(WIDTH, HEIGHT);
        root.setPadding(new Insets(10));

        StackPane titleArea = createTitleArea();
        StackPane imageArea = createSplashImageArea();

        Label loadingLabel = createOverlayLabel("Loading", 18);
        Label loadingDot = createOverlayLabel("●", 21);
        loadingDot.setTextFill(Color.DODGERBLUE);
        loadingDot.setEffect(new DropShadow(6, Color.DODGERBLUE));
        StackPane loadingArea = new StackPane(loadingLabel, loadingDot);
        loadingArea.setAlignment(Pos.CENTER);
        loadingDot.translateXProperty().bind(
                loadingLabel.widthProperty()
                        .add(loadingDot.widthProperty())
                        .divide(2)
                        .add(3.5)
        );

        FadeTransition blinkingDot = createBlinkingAnimation(loadingDot);
        VBox information = createInformationArea(loadingArea);

        root.setTop(titleArea);
        root.setCenter(imageArea);
        root.setBottom(information);
        BorderPane.setAlignment(titleArea, Pos.CENTER);
        BorderPane.setAlignment(imageArea, Pos.CENTER);

        stage.setTitle(AppConstants.TITLE);
        stage.setScene(new Scene(root, WIDTH, HEIGHT));
        stage.show();

        PauseTransition pause = new PauseTransition(Duration.seconds(5));
        pause.setOnFinished(event -> {
            blinkingDot.stop();
            new MainMenuScreen(stage).show();
        });
        pause.play();
    }

    private StackPane createSplashImageArea() {
        InputStream stream = Objects.requireNonNull(
                getClass().getResourceAsStream("/images/tetris-splash.png"),
                "Could not find /images/tetris-splash.png"
        );

        Image image = new Image(stream);
        BackgroundSize fillArea = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false,
                false,
                false,
                true
        );
        BackgroundImage backgroundImage = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                fillArea
        );

        StackPane imageArea = new StackPane();
        imageArea.setMinSize(0, 0);

        StackPane pictureLayer = new StackPane();
        pictureLayer.setBackground(new Background(backgroundImage));
        pictureLayer.prefWidthProperty().bind(imageArea.widthProperty());
        pictureLayer.prefHeightProperty().bind(imageArea.heightProperty());
        pictureLayer.setTranslateX(50);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(imageArea.widthProperty());
        clip.heightProperty().bind(imageArea.heightProperty());
        imageArea.setClip(clip);
        imageArea.getChildren().add(pictureLayer);
        return imageArea;
    }

    private StackPane createTitleArea() {
        Text title = new Text(AppConstants.TITLE);
        title.setFont(Font.font(
                "Arial Rounded MT Bold",
                FontWeight.EXTRA_BOLD,
                62
        ));
        title.setFill(Color.BLACK);
        title.setEffect(new DropShadow(3, Color.rgb(255, 255, 255, 0.9)));

        StackPane titleArea = new StackPane(title);
        titleArea.setMaxSize(
                StackPane.USE_PREF_SIZE,
                StackPane.USE_PREF_SIZE
        );
        titleArea.setPadding(new Insets(8, 18, 8, 18));
        titleArea.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.85);" +
                "-fx-background-radius: 18px;"
        );
        return titleArea;
    }

    private Label createOverlayLabel(String text, double fontSize) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, fontSize));
        label.setTextFill(Color.BLACK);
        label.setEffect(new DropShadow(5, Color.WHITE));
        return label;
    }

    private FadeTransition createBlinkingAnimation(Label loadingDot) {
        FadeTransition animation = new FadeTransition(
                Duration.millis(450),
                loadingDot
        );
        animation.setFromValue(1.0);
        animation.setToValue(0.25);
        animation.setAutoReverse(true);
        animation.setCycleCount(Animation.INDEFINITE);
        animation.play();
        return animation;
    }

    private VBox createInformationArea(StackPane loadingArea) {
        Text groupHeading = new Text("Group: ");
        groupHeading.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        groupHeading.setFill(Color.BLACK);

        Text groupName = new Text("PG7");
        groupName.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        groupName.setFill(Color.BLACK);

        TextFlow group = new TextFlow(groupHeading, groupName);
        group.setTextAlignment(TextAlignment.CENTER);
        group.setMaxWidth(WIDTH - 30);

        Text courseCodeHeading = new Text("Course Code: ");
        courseCodeHeading.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        courseCodeHeading.setFill(Color.BLACK);

        Text courseCodeValue = new Text("2006ICT");
        courseCodeValue.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        courseCodeValue.setFill(Color.BLACK);

        TextFlow courseCode = new TextFlow(courseCodeHeading, courseCodeValue);
        courseCode.setTextAlignment(TextAlignment.CENTER);
        courseCode.setMaxWidth(WIDTH - 30);

        Text authorHeading = new Text("Authors: ");
        authorHeading.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        authorHeading.setFill(Color.BLACK);

        Text authorNames = new Text(AppConstants.AUTHOR_NAMES);
        authorNames.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        authorNames.setFill(Color.BLACK);

        TextFlow authors = new TextFlow(authorHeading, authorNames);
        authors.setTextAlignment(TextAlignment.CENTER);
        authors.setMaxWidth(WIDTH - 30);

        Label builtInJava = createOverlayLabel("BUILT IN JAVA", 14);

        VBox information = new VBox(
                6,
                loadingArea,
                group,
                courseCode,
                authors,
                builtInJava
        );
        information.setAlignment(Pos.CENTER);
        information.setPadding(new Insets(8, 15, 5, 15));
        return information;
    }
}
