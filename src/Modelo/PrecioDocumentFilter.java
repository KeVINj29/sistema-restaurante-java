/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class PrecioDocumentFilter extends DocumentFilter {

    private final NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
    private final JTextComponent component;
    private boolean isUpdating = false;

    public PrecioDocumentFilter(JTextComponent component) {
        this.component = component;
        formatter.setGroupingUsed(true); // Habilitar separadores de miles (comas)
        formatter.setMinimumFractionDigits(2); // Mostrar siempre dos decimales (para centavos)
        formatter.setMaximumFractionDigits(2);
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        String text = fb.getDocument().getText(0, fb.getDocument().getLength());
        text += string;
        if (isValidPrice(text)) {
            super.insertString(fb, offset, string, attr);
            formatAndDisplay();
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
        String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
        if (isValidPrice(newText) || newText.isEmpty() || text.isEmpty()) {
            super.replace(fb, offset, length, text, attrs);
            formatAndDisplay();
        }
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        super.remove(fb, offset, length);
        formatAndDisplay();
    }

private boolean isValidPrice(String text) {
    if (text.isEmpty() || text.equals("$ ")) {
        return true;
    }
    String numericPart = text.replace("$ ", "").replace(",", ""); // Remover formato para intentar parsear
    try {
        if (numericPart.isEmpty() || numericPart.equals(".")) { // Permitir solo el punto inicial
            return true;
        }
        Double.parseDouble(numericPart); // Intentar parsear como Double (permite el punto decimal)
        return true;
    } catch (NumberFormatException e) {
        return false;
    }
}

    private void formatAndDisplay() {
        if (isUpdating) {
            return;
        }
        isUpdating = true;
        try {
            String text = component.getText();
            if (!text.isEmpty()) {
                Number number = formatter.parse(text);
                component.setText("$ " + formatter.format(number));
            } else {
                component.setText("$ ");
            }
        } catch (ParseException ex) {
            // Esto no debería ocurrir si isValidPrice funciona correctamente
        } finally {
            isUpdating = false;
        }
    }

    public double getPrecioValue() {
        try {
            String text = component.getText().replace("$ ", "").replace(",", "");
            return formatter.parse(text).doubleValue();
        } catch (ParseException e) {
            return 0.0; // O algún valor por defecto o lanzar una excepción
        }
    }
}