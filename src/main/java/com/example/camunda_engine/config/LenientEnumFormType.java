package com.example.camunda_engine.config;

import java.util.Map;

import org.camunda.bpm.engine.impl.form.type.EnumFormType;
import org.camunda.bpm.engine.variable.Variables;
import org.camunda.bpm.engine.variable.value.TypedValue;

/**
 * Version tolérante de EnumFormType : si la valeur courante de la variable
 * n'est pas dans la liste d'options, on la retourne telle quelle au lieu de
 * lancer une exception. Cela couvre les cas où les BPMNs réutilisent le même
 * nom de variable avec des listes d'options différentes selon les tâches.
 */
public class LenientEnumFormType extends EnumFormType {

    public LenientEnumFormType(Map<String, String> values) {
        super(values);
    }

    @Override
    public TypedValue convertToFormValue(TypedValue modelValue) {
        if (modelValue == null || modelValue.getValue() == null) {
            return modelValue;
        }
        try {
            return super.convertToFormValue(modelValue);
        } catch (Exception e) {
            // Valeur absente de la liste : on la retourne telle quelle
            return Variables.stringValue(String.valueOf(modelValue.getValue()));
        }
    }
}
