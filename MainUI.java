import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.DecimalFormat;

public class MainUI extends Application {

    private TextArea inputArea;
    private Label burstinessLabel;
    private Label complexityLabel;
    private Label verdictLabel;
    private VBox resultsBox;

    @Override
    public void start(Stage primaryStage) {
        // Root Layout
        VBox root = new VBox(20);
        root.getStyleClass().add("root");
        root.setAlignment(Pos.TOP_CENTER);

        // Title
        Label titleLabel = new Label("AI Content Detector");
        titleLabel.getStyleClass().add("label-title");
        Label subtitleLabel = new Label("Analyze text for AI generation patterns (Burstiness & Entropy)");
        subtitleLabel.getStyleClass().add("label-subtitle");

        // Input Section
        VBox inputBox = createInputBox("Enter Text to Analyze", "Paste article, essay, or paragraph here...");
        VBox.setVgrow(inputBox, Priority.ALWAYS);

        // Action Button
        Button checkButton = new Button("Detect AI Patterns");
        checkButton.getStyleClass().add("button");
        checkButton.setOnAction(e -> performAnalysis());

        // Results Section (Initially hidden)
        resultsBox = new VBox(15);
        resultsBox.getStyleClass().add("result-box");
        resultsBox.setMaxWidth(600);
        resultsBox.setVisible(false);

        burstinessLabel = new Label();
        burstinessLabel.getStyleClass().add("result-text");
        
        complexityLabel = new Label();
        complexityLabel.getStyleClass().add("result-text");

        verdictLabel = new Label();

        resultsBox.getChildren().addAll(
            new Label("Pattern Analysis:"), 
            burstinessLabel, 
            complexityLabel, 
            new Separator(), 
            verdictLabel
        );

        // Add to root
        root.getChildren().addAll(titleLabel, subtitleLabel, inputBox, checkButton, resultsBox);

        // Scene
        Scene scene = new Scene(root, 900, 650);
        
        // Load CSS
        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("CSS not found. Ensure styles.css is in the same folder.");
        }

        primaryStage.setTitle("AI Content Detector - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Reference the text area
        inputArea = (TextArea) inputBox.getChildren().get(1);
    }

    private VBox createInputBox(String title, String placeholder) {
        VBox box = new VBox(10);
        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        
        TextArea area = new TextArea();
        area.setPromptText(placeholder);
        area.setWrapText(true);
        area.setPrefRowCount(20); 
        
        box.getChildren().addAll(lbl, area);
        return box;
    }

    private void performAnalysis() {
        String text = inputArea.getText();

        if (text.trim().isEmpty() || text.split("\\s+").length < 10) {
            showAlert("Not Enough Text", "Please enter at least 10 words for a valid analysis.");
            return;
        }

        // Run Logic
        AIDetector.Result result = AIDetector.analyzeText(text);

        // Format
        DecimalFormat df = new DecimalFormat("#.##");
        
        burstinessLabel.setText("• Burstiness (Sentence Var): " + df.format(result.burstiness) + " (Lower = More Robot-like)");
        complexityLabel.setText("• Avg Word Complexity: " + df.format(result.complexity));

        if (result.isLikelyAI) {
            verdictLabel.setText("Verdict: LIKELY AI GENERATED (" + (int)result.aiConfidence + "% Confidence)");
            verdictLabel.getStyleClass().setAll("verdict-suspected");
        } else {
            verdictLabel.setText("Verdict: LIKELY HUMAN WRITTEN");
            verdictLabel.getStyleClass().setAll("verdict-clean");
        }

        resultsBox.setVisible(true);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}