import java.util.*;

public class ShuntingYardCalculator {

    // Operator precedence
    private static final Map<String, Integer> precedence = new HashMap<>();
    private static final Map<String, Boolean> rightAssociative = new HashMap<>();

    static {
        precedence.put("+", 1);
        precedence.put("-", 1);
        precedence.put("*", 2);
        precedence.put("/", 2);
        precedence.put("^", 3);

        // Exponentiation is right-associative
        rightAssociative.put("^", true);
    }

    // Validate expression (basic check for balanced parentheses)
    public static boolean validateExpression(String expr) {
        int balance = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') balance++;
            else if (c == ')') balance--;
            if (balance < 0) return false; // closing before opening
        }
        return balance == 0;
    }

    // Convert infix to postfix using Shunting Yard Algorithm
    public static List<String> infixToPostfix(String expr) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();

        // Tokenize by space or operator
        StringTokenizer tokenizer = new StringTokenizer(expr, "+-*/^() ", true);

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (token.isEmpty()) continue;

            if (isNumber(token)) {
                output.add(token);
            } else if (isOperator(token)) {
                while (!operators.isEmpty() && isOperator(operators.peek())) {
                    String top = operators.peek();
                    if ((rightAssociative.getOrDefault(token, false) && precedence.get(token) < precedence.get(top)) ||
                        (!rightAssociative.getOrDefault(token, false) && precedence.get(token) <= precedence.get(top))) {
                        output.add(operators.pop());
                    } else break;
                }
                operators.push(token);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }
                if (operators.isEmpty() || !operators.peek().equals("(")) {
                    throw new IllegalArgumentException("Invalid expression: Unbalanced parentheses");
                }
                operators.pop(); // remove "("
            } else {
                throw new IllegalArgumentException("Invalid token: " + token);
            }
        }

        while (!operators.isEmpty()) {
            String op = operators.pop();
            if (op.equals("(") || op.equals(")")) {
                throw new IllegalArgumentException("Invalid expression: Unbalanced parentheses");
            }
            output.add(op);
        }

        return output;
    }

    // Evaluate postfix expression
    public static double evaluatePostfix(List<String> postfix) {
        Stack<Double> stack = new Stack<>();
        for (String token : postfix) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isOperator(token)) {
                if (stack.size() < 2) throw new IllegalArgumentException("Invalid postfix expression");
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/": stack.push(a / b); break;
                    case "^": stack.push(Math.pow(a, b)); break;
                }
            }
        }
        if (stack.size() != 1) throw new IllegalArgumentException("Invalid postfix evaluation");
        return stack.pop();
    }

    // Helpers
    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isOperator(String s) {
        return precedence.containsKey(s);
    }

    // Main demo
    public static void main(String[] args) {
        String[] examples = {
            "(3 + 4) * 2 / (1 - 5)",
            "3 + 4 * 2 / (1 - 5) ^ 2 ^ 3",
            "10 + (2 * 3)",
            "(2 ^ 3) ^ 2"
        };

        for (String expr : examples) {
            System.out.println("Input: " + expr);
            try {
                if (!validateExpression(expr)) {
                    System.out.println("Invalid expression: Unbalanced parentheses");
                    continue;
                }
                List<String> postfix = infixToPostfix(expr);
                System.out.println("Postfix: " + String.join(" ", postfix));
                double result = evaluatePostfix(postfix);
                System.out.println("Result: " + result);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
            System.out.println();
        }
    }
}