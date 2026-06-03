package com.calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CalculatorController {

    @FXML
    private TextField display;
    
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean newInput = false;
    private StringBuilder history = new StringBuilder();

    @FXML
    public void handleButton(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String value = btn.getText();

        switch (value) {
            case "C" -> clearAll();
            case "←" -> backspace();
            case "=" -> calculate();
            case "+", "-", "*", "/" -> setOperator(value);
            case "+/-" -> negate();
            case "%" -> percent();
            case "H" -> showHistory();
            case "math" -> showMathFunctions();
            default -> appendNumber(value);
        }
    }

    private void appendNumber(String num) {
    if (newInput) {
        currentInput = "";
        newInput = false;
    }
    
    // "0" давхардахгүй байх
    if (num.equals("0") && currentInput.equals("0")) return;
    
    // "." давхардахгүй байх
    if (num.equals(".") && currentInput.contains(".")) return;
    
    // Эхлэлд "." дарвал "0." болгох
    if (num.equals(".") && currentInput.isEmpty()) {
        currentInput = "0.";
        display.setText(currentInput);
        return;
    }
    
    // Эхлэлд "0" байхад тоо дарвал "0" арилах
    if (currentInput.equals("0") && !num.equals(".")) {
        currentInput = num;
        display.setText(currentInput);
        return;
    }
    
    currentInput += num;
    display.setText(currentInput);
}

    private void setOperator(String op) {
        firstNumber = Double.parseDouble(currentInput.isEmpty() ? "0" : currentInput);
        operator = op;
        display.setText(currentInput + " " + op);
        newInput = true;
    }

    private void calculate() {
        if (operator.isEmpty() || currentInput.isEmpty()) return;
        double second = Double.parseDouble(currentInput);
        double result = switch (operator) {
            case "+" -> firstNumber + second;
            case "-" -> firstNumber - second;
            case "*" -> firstNumber * second;
            case "/" -> second != 0 ? firstNumber / second : Double.NaN;
            default -> 0;
        };
        String expr = firstNumber + " " + operator + " " + second + " = " + result;
        history.append(expr).append("\n");
        display.setText(String.valueOf(result));
        currentInput = String.valueOf(result);
        operator = "";
        newInput = true;
    }

    private void clearAll() {
        currentInput = ""; operator = ""; firstNumber = 0;
        display.setText("0");
    }

    private void backspace() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            display.setText(currentInput.isEmpty() ? "0" : currentInput);
        }
    }

    private void negate() {
        if (!currentInput.isEmpty()) {
            double val = Double.parseDouble(currentInput) * -1;
            currentInput = String.valueOf(val);
            display.setText(currentInput);
        }
    }

    private void percent() {
        if (!currentInput.isEmpty()) {
            double val = Double.parseDouble(currentInput) / 100;
            currentInput = String.valueOf(val);
            display.setText(currentInput);
        }
    }

    private void showHistory() {
    Stage historyStage = new Stage();
    historyStage.setTitle("History");

    TextArea textArea = new TextArea();
    textArea.setText(history.length() == 0 ? "No history yet" : history.toString());
    textArea.setEditable(false);
    textArea.setStyle("-fx-font-size: 14px;");

    Scene scene = new Scene(textArea, 300, 400);
    historyStage.setScene(scene);
    historyStage.show();
    }

    private void showMathFunctions() {
    Stage mathStage = new Stage();
    mathStage.setTitle("Math Functions");

    VBox vbox = new VBox(10);
    vbox.setStyle("-fx-padding: 20; -fx-background-color: #FF85C2;");

    String[] funcs = {"sin", "cos", "tan", "sqrt", "log", "ln", "x²"};

    for (String func : funcs) {
        Button btn = new Button(func);
        btn.setMinWidth(200);
        btn.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-font-size: 16px;");
        btn.setOnAction(e -> applyMathFunction(func));
        vbox.getChildren().add(btn);
    }

    Scene scene = new Scene(vbox, 240, 380);
    mathStage.setScene(scene);
    mathStage.show();
}

private void applyMathFunction(String func) {
    if (currentInput.isEmpty()) return;
    double val = Double.parseDouble(currentInput);
    double result = switch (func) {
        case "sin"  -> Math.sin(Math.toRadians(val));
        case "cos"  -> Math.cos(Math.toRadians(val));
        case "tan"  -> Math.tan(Math.toRadians(val));
        case "sqrt" -> Math.sqrt(val);
        case "log"  -> Math.log10(val);
        case "ln"   -> Math.log(val);
        case "x²"   -> Math.pow(val, 2);
        default     -> val;
    };
    history.append(func).append("(").append(val).append(") = ").append(result).append("\n");
    currentInput = String.valueOf(result);
    display.setText(currentInput);
    }
}