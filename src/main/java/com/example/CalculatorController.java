package com.example;

import java.util.Stack;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class CalculatorController {

    @FXML
    private TextField txt_utga1;

    private boolean isStartNumber = true;

    @FXML
    void clear(ActionEvent event) {
        txt_utga1.clear();
        isStartNumber = true;
    }

    @FXML
    void arilgah(ActionEvent event) {
        String text = txt_utga1.getText();
        if (!text.isEmpty() && !text.equals("Алдаа")) {
            if (text.endsWith(" ")) {
                txt_utga1.setText(text.substring(0, text.length() - 2));
            } else {
                txt_utga1.setText(text.substring(0, text.length() - 1));
            }
            if (txt_utga1.getText().isEmpty()) {
                isStartNumber = true;
            }
        }
    }

    @FXML
    void haalt(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String haaltTamdagt = btn.getText();
        String currentText = txt_utga1.getText();

        if (isStartNumber || currentText.equals("Алдаа")) {
            txt_utga1.setText(haaltTamdagt + " ");
            isStartNumber = false;
        } else {
            txt_utga1.appendText(" " + haaltTamdagt + " ");
        }
    }

    @FXML
    void onNemehHasah(ActionEvent event) {
        String currentText = txt_utga1.getText().trim();

        if (currentText.isEmpty() || currentText.equals("Алдаа")) {
            return;
        }

        try {
            double value = Double.parseDouble(currentText);
            value *= -1;
            if (value % 1 == 0) {
                txt_utga1.setText(String.valueOf((long) value));
            } else {
                txt_utga1.setText(String.valueOf(value));
            }
        } catch (NumberFormatException e) {
            txt_utga1.appendText(" -");
        }
    }

    @FXML
    void onNumbersClick(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String number = btn.getText();

        if (isStartNumber || txt_utga1.getText().equals("Алдаа")) {
            txt_utga1.setText(number);
            isStartNumber = false;
        } else {
            txt_utga1.appendText(number);
        }
    }

    @FXML
    void onOperatorClick(ActionEvent event) {
        String currentText = txt_utga1.getText();
        if (currentText.isEmpty() || currentText.equals("Алдаа")) {
            return;
        }

        String op = ((Button) event.getSource()).getText();
        
        // Хэрэв санамсаргүй байдлаар x^n товчлуур энэ функц руу орж ирвэл засах хамгаалалт
        if (op.equals("x^n")) {
            op = "^";
        }

        txt_utga1.appendText(" " + op + " ");
        isStartNumber = false;
    }

    @FXML
    void zereg(ActionEvent event) {
        String currentText = txt_utga1.getText();
        if (currentText.isEmpty() || currentText.equals("Алдаа")) {
            return;
        }
        // ЭНД ЗАССАН: Дэлгэц дээр "x^n" биш, шууд "^" гэж хэвлэнэ
        txt_utga1.appendText(" ^ ");
        isStartNumber = false;
    }

    @FXML
    void tentsvv(ActionEvent event) {
        String expression = txt_utga1.getText();

        if (expression.isEmpty() || expression.equals("Алдаа")) {
            return;
        }

        try {
            double result = evaluateExpression(expression);
            
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                txt_utga1.setText("Алдаа");
            } else if (result % 1 == 0) {
                txt_utga1.setText(String.valueOf((long) result));
            } else {
                txt_utga1.setText(String.valueOf(result));
            }
        } catch (Exception e) {
            txt_utga1.setText("Алдаа");
        }
        isStartNumber = true;
    }

    private double evaluateExpression(String expr) {
        expr = expr.replaceAll("\\s+", " ").trim();
        String[] tokens = expr.split(" ");

        Stack<Double> values = new Stack<>();
        Stack<String> operators = new Stack<>();

        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];
            if (token.isEmpty()) continue;

            if (token.matches("-?\\d+(\\.\\d+)?")) {
                values.push(Double.parseDouble(token));
            }
            else if (token.equals("(")) {
                operators.push(token);
            }
            else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    values.push(applyOp(operators.pop(), values.pop(), values.pop()));
                }
                if (!operators.isEmpty()) operators.pop();
            }
            else if (token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/") || token.equals("^")) {
                while (!operators.isEmpty() && hasPrecedence(token, operators.peek())) {
                    values.push(applyOp(operators.pop(), values.pop(), values.pop()));
                }
                operators.push(token);
            }
        }

        while (!operators.isEmpty()) {
            if (operators.peek().equals("(")) return 0;
            values.push(applyOp(operators.pop(), values.pop(), values.pop()));
        }

        return values.isEmpty() ? 0 : values.pop();
    }

    private boolean hasPrecedence(String op1, String op2) {
        if (op2.equals("(") || op2.equals(")")) return false;
        if (op1.equals("^") && !op2.equals("^")) return false;
        if ((op1.equals("*") || op1.equals("/")) && (op2.equals("+") || op2.equals("-"))) return false;
        return true;
    }

    private double applyOp(String op, double b, double a) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": 
                if (b == 0) throw new UnsupportedOperationException();
                return a / b;
            case "^": return Math.pow(a, b);
        }
        return 0;
    }
}