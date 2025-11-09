package com.wahyu.kalkulatorwahyu;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;
    private boolean lastNumeric;
    private boolean stateError;
    private boolean lastDot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvResult = findViewById(R.id.tvResult);
    }

    public void onDigit(View view) {
        if (stateError) {
            tvResult.setText(((MaterialButton) view).getText());
            stateError = false;
        } else {
            tvResult.append(((MaterialButton) view).getText());
        }
        lastNumeric = true;
    }

    public void onOperator(View view) {
        if (lastNumeric && !stateError) {
            tvResult.append(" " + ((MaterialButton) view).getText() + " ");
            lastNumeric = false;
            lastDot = false;
        }
    }

    public void onDot(View view) {
        if (lastNumeric && !stateError && !lastDot) {
            tvResult.append(".");
            lastNumeric = false;
            lastDot = true;
        }
    }

    public void onClear(View view) {
        tvResult.setText("");
        lastNumeric = false;
        stateError = false;
        lastDot = false;
    }

    public void onEqual(View view) {
        if (lastNumeric && !stateError) {
            String txt = tvResult.getText().toString();
            try {
                double result = evaluateExpression(txt);
                // if result is integer, show without decimal .0
                if (result == (long) result) {
                    tvResult.setText(String.valueOf((long) result));
                } else {
                    tvResult.setText(String.valueOf(result));
                }
                lastDot = true;
            } catch (Exception e) {
                tvResult.setText("Error");
                stateError = true;
                lastNumeric = false;
            }
        }
    }

    // Simple evaluator supporting + - * / and parentheses
    private double evaluateExpression(String str) {
        // remove multiple spaces
        final String s = str.replaceAll("\\s+", "");
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < s.length()) ? s.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < s.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(s.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                return x;
            }
        }.parse();
    }
}
