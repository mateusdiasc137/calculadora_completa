package com.mateus_dias.calculadora_completa;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    boolean operatorAppeared = false; // verifica se algum operador foi usado
    boolean justCalculated = false; // verifica se a ultima ação foi calcular

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void typing(View view) {
        EditText edt = (EditText) findViewById(R.id.editTextMain);
        Button btn = (Button) view;
        String tag = view.getTag().toString();
        String edt_text = edt.getText().toString();

        // limpa a tela depois de um calculo ou erro
        if((justCalculated && !tag.equals("operator")) || getString(R.string.error_msg).equals(edt_text))
            clearScreen(edt);

        edt_text = edt.getText().toString(); // atualiza o texto
        String btn_text = btn.getText().toString();

        // trata o uso de números negativos
        if(btn_text.equals(getString(R.string.minus)) && (edt_text.isEmpty() || edt_text.charAt(edt_text.length() - 1) == ' ' ))
            btn_text = "-";
        else // trata o uso de pontos e operadores
            if(tag.equals("dot"))
                if(operatorAppeared){
                    int pos = edt_text.indexOf(' ');
                    String sub_str = edt_text.substring(pos + 3);
                    if(sub_str.contains(".")) return;
                }else{
                    if(edt_text.contains(".")) return;
                }
            else if(tag.equals("operator")){
                if(edt_text.isEmpty() || operatorAppeared || edt_text.equals("-")) return;
                operatorAppeared = true;
            }

        String concat_text = edt_text + btn_text;
        edt.setText(concat_text);
        justCalculated = false;
    }

    public void delete(View view) {
        EditText edt = (EditText) findViewById(R.id.editTextMain);
        String edt_text = edt.getText().toString();

        // trata tela vazia
        if(edt_text.isEmpty())
            return;

        char last = edt_text.charAt(edt_text.length() - 1);

        // testa se é uma operação, toda op é separada por ' ' então deve apagar 3 char
        if (last == ' ') {
            edt_text = edt_text.substring(0, edt_text.length() - 3);
            operatorAppeared = false;
        } else {
            edt_text = edt_text.substring(0, edt_text.length() - 1);
        }

        edt.setText(edt_text);
        justCalculated = false;
    }

    public void clearScreen(View view){
        EditText edt = (EditText) findViewById(R.id.editTextMain);
        edt.setText("");
        operatorAppeared = false;
        justCalculated = false;
    }

    public void calculate(View view){
        EditText edt = (EditText) findViewById(R.id.editTextMain);
        String edt_text = edt.getText().toString();

        // trata tela vazia e operação incompleta
        if(edt_text.isEmpty() || !operatorAppeared)
            return;

        // limpa a tela após uma mensagem de erro
        if(edt_text.equals(getString(R.string.error_msg))){
            clearScreen(view);
            return;
        }

        int pos = edt_text.indexOf(' '); // toda op é separada por ' ', ex: " + "
        String valor1_txt = edt_text.substring(0, pos);
        char operation = edt_text.charAt(pos + 1);
        String valor2_txt = edt_text.substring(pos + 3);

        // previne erros de digitação dos numeros
        try {
            if(valor1_txt.equals(".") || valor1_txt.equals("-") || valor1_txt.isEmpty() || valor2_txt.equals(".") || valor2_txt.equals("-") || valor2_txt.isEmpty())
                throw new RuntimeException(getString(R.string.error_msg));
        } catch (RuntimeException e) {
            edt.setText(e.getMessage());
            return;
        }

        double valor1 = Double.parseDouble(valor1_txt);
        double valor2 = Double.parseDouble(valor2_txt);
        double result;

        try {
            switch (operation){
                case '+':
                    result = valor1 + valor2;
                    break;
                case '-':
                    result = valor1 - valor2;
                    break;
                case 'x':
                    result = valor1 * valor2;
                    break;
                case '/':
                    if(valor2 == 0) throw new ArithmeticException(getString(R.string.error_msg));
                    result = valor1 / valor2;
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + operation);

            }
        }catch(Exception e) {
            edt.setText(e.getMessage());
            return;
        }

        edt.setText(String.valueOf(result));
        operatorAppeared = false;
        justCalculated = true;
    }
}