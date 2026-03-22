package com.example.pt2025_30422_buda_cornel_assigment2.GUI;

import com.example.pt2025_30422_buda_cornel_assigment2.businessLogic.Logger;
import com.example.pt2025_30422_buda_cornel_assigment2.businessLogic.SelectionPolicy;
import com.example.pt2025_30422_buda_cornel_assigment2.businessLogic.SimulationManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class SimulationFrame extends Application {
    private TextField tfClients, tfQueues, tfSimTime;
    private TextField tfArrMin, tfArrMax, tfSrvMin, tfSrvMax;
    private ComboBox<SelectionPolicy> cbPolicy;
    private Button btnStart;
    private TextArea taLog;

    @Override
    public void start(Stage primaryStage) {
        tfClients = new TextField("10");
        tfQueues  = new TextField("2");
        tfSimTime = new TextField("30");
        tfArrMin  = new TextField("10");
        tfArrMax  = new TextField("100");
        tfSrvMin  = new TextField("3");
        tfSrvMax  = new TextField("9");

        cbPolicy = new ComboBox<>();
        cbPolicy.getItems().addAll(SelectionPolicy.SHORTEST_QUEUE, SelectionPolicy.SHORTEST_TIME);
        cbPolicy.getSelectionModel().select(SelectionPolicy.SHORTEST_TIME);

        btnStart = new Button("Start");
        btnStart.setOnAction(e -> onStart());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Clients (N):"),tfClients);
        form.addRow(1, new Label("Queues (Q):"),tfQueues);
        form.addRow(2, new Label("Sim Time:"),tfSimTime);
        form.addRow(3, new Label("Arr Min:"),tfArrMin);
        form.addRow(4, new Label("Arr Max:"),tfArrMax);
        form.addRow(5, new Label("Srv Min:"),tfSrvMin);
        form.addRow(6, new Label("Srv Max:"),tfSrvMax);
        form.addRow(7, new Label("Policy:"),cbPolicy);
        form.add(btnStart, 1, 8);

        taLog = new TextArea();
        taLog.setEditable(false);
        taLog.setPrefRowCount(15);

        VBox root = new VBox(10,
                form,
                new Separator(),
                new Label("Log of events:"),
                taLog
        );
        root.setPadding(new Insets(10));

        primaryStage.setTitle("Queue Simulation");
        primaryStage.setScene(new Scene(root, 500, 600));
        primaryStage.show();
    }

    private void onStart() {
        btnStart.setDisable(true);
        taLog.clear();
        int N = Integer.parseInt(tfClients.getText());
        int Q = Integer.parseInt(tfQueues.getText());
        int T = Integer.parseInt(tfSimTime.getText());
        int aMin = Integer.parseInt(tfArrMin.getText());
        int aMax = Integer.parseInt(tfArrMax.getText());
        int sMin = Integer.parseInt(tfSrvMin.getText());
        int sMax = Integer.parseInt(tfSrvMax.getText());
        SelectionPolicy policy = cbPolicy.getValue();

        Consumer<String> logger = line -> {
            Platform.runLater(() -> taLog.appendText(line + "\n"));
            Logger.log(line);
        };

        SimulationManager sim = new SimulationManager(
                T,
                N,
                aMin, aMax,
                sMin, sMax,
                Q,
                policy,
                logger
        );

        new Thread(sim).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
