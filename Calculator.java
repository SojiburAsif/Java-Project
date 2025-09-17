// File: Calculator.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class Calculator extends JFrame {
    private final JTextField display;
    private boolean startNewNumber = true;

    public Calculator() {
        setTitle("Simple Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6,6));

        display = new JTextField("0");
        display.setFont(new Font("Monospaced", Font.BOLD, 28));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(display, BorderLayout.NORTH);

        String[] buttons = {
            "C", "←", "√", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        };

        JPanel panel = new JPanel(new GridLayout(5, 4, 6, 6));
        for (String t : buttons) {
            JButton btn = new JButton(t);
            btn.setFont(new Font("SansSerif", Font.BOLD, 20));
            btn.addActionListener(new ButtonListener());
            panel.add(btn);
        }

        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        add(panel, BorderLayout.CENTER);

        addKeyBindings(panel);

        setVisible(true);
    }

    private void addKeyBindings(JPanel panel) {
        InputMap im = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = panel.getActionMap();

        String keys = "0123456789.+-*/";
        for (char c : keys.toCharArray()) {
            im.put(KeyStroke.getKeyStroke(c), "key_" + c);
            am.put("key_" + c, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    append(String.valueOf(c));
                }
            });
        }
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "equals");
        am.put("equals", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                evaluate();
            }
        });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "back");
        am.put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backspace();
            }
        });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear");
        am.put("clear", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });
    }

    private class ButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String cmd = ((JButton)e.getSource()).getText();
            switch (cmd) {
                case "C": clearAll(); break;
                case "←": backspace(); break;
                case "=": evaluate(); break;
                case "√": squareRoot(); break;
                case "±": toggleSign(); break;
                default:
                    if ("0123456789.".contains(cmd)) {
                        append(cmd);
                    } else {
                        appendOperator(cmd);
                    }
                    break;
            }
        }
    }

    private void append(String s) {
        if (startNewNumber) {
            if (s.equals(".")) {
                display.setText("0.");
                startNewNumber = false;
            } else {
                display.setText(s);
                startNewNumber = false;
            }
        } else {
            if (s.equals(".") && currentNumberHasDot()) return;
            display.setText(display.getText() + s);
        }
    }

    private boolean currentNumberHasDot() {
        String text = display.getText();
        int i = text.length() - 1;
        while (i >= 0 && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) i--;
        return text.substring(i+1).contains(".");
    }

    private void appendOperator(String op) {
        String text = display.getText();
        if (text.isEmpty()) return;
        char last = text.charAt(text.length()-1);
        if ("+-*/".indexOf(last) >= 0) {
            display.setText(text.substring(0, text.length()-1) + op);
        } else {
            display.setText(text + op);
        }
        startNewNumber = true;
    }

    private void clearAll() {
        display.setText("0");
        startNewNumber = true;
    }

    private void backspace() {
        String text = display.getText();
        if (text.length() <= 1) {
            display.setText("0");
            startNewNumber = true;
            return;
        }
        display.setText(text.substring(0, text.length()-1));
    }

    private void toggleSign() {
        String text = display.getText();
        int i = text.length() - 1;
        while (i >= 0 && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) i--;
        String prefix = text.substring(0, i+1);
        String numStr = text.substring(i+1);
        if (numStr.isEmpty()) return;
        try {
            double v = Double.parseDouble(numStr);
            v = -v;
            display.setText(prefix + formatDouble(v));
        } catch (NumberFormatException ignored) {}
    }

    private void squareRoot() {
        String text = display.getText();
        int i = text.length() - 1;
        while (i >= 0 && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) i--;
        String prefix = text.substring(0, i+1);
        String numStr = text.substring(i+1);
        if (numStr.isEmpty()) return;
        try {
            double v = Double.parseDouble(numStr);
            if (v < 0) {
                display.setText("Error");
                startNewNumber = true;
                return;
            }
            v = Math.sqrt(v);
            display.setText(prefix + formatDouble(v));
            startNewNumber = true;
        } catch (NumberFormatException ignored) {}
    }

    private void evaluate() {
        String expr = display.getText();
        while (!expr.isEmpty() && "+-*/".indexOf(expr.charAt(expr.length()-1)) >= 0) {
            expr = expr.substring(0, expr.length()-1);
        }
        if (expr.isEmpty()) return;

        try {
            double result = evalExpression(expr);
            display.setText(formatDouble(result));
        } catch (Exception ex) {
            display.setText("Error");
        }
        startNewNumber = true;
    }

    // Simple expression evaluator using Shunting-Yard algorithm
    private double evalExpression(String expr) {
        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i)=='.')) {
                    sb.append(expr.charAt(i));
                    i++;
                }
                values.push(Double.parseDouble(sb.toString()));
                continue;
            }
            if ("+-*/".indexOf(c) >= 0) {
                while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(c)) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(c);
            }
            i++;
        }
        while (!ops.isEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }
        return values.pop();
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return b == 0 ? Double.NaN : a / b;
        }
        return 0;
    }

    private String formatDouble(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) return "Error";
        if (Math.abs(d - (long)d) < 1e-12) {
            return String.format("%d", (long)d);
        } else {
            return String.format("%s", d);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Calculator::new);
    }
}
