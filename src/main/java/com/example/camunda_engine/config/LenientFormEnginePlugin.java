package com.example.camunda_engine.config;

import org.camunda.bpm.engine.impl.bpmn.parser.BpmnParse;
import org.camunda.bpm.engine.impl.cfg.AbstractProcessEnginePlugin;
import org.camunda.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.camunda.bpm.engine.impl.form.type.AbstractFormFieldType;
import org.camunda.bpm.engine.impl.form.type.BooleanFormType;
import org.camunda.bpm.engine.impl.form.type.DateFormType;
import org.camunda.bpm.engine.impl.form.type.EnumFormType;
import org.camunda.bpm.engine.impl.form.type.FormTypes;
import org.camunda.bpm.engine.impl.form.type.StringFormType;
import org.camunda.bpm.engine.impl.util.xml.Element;
import org.springframework.stereotype.Component;

/**
 * Plugin moteur Camunda qui remplace chaque EnumFormType par LenientEnumFormType.
 * Solution générique : aucun BPMN n'est modifié.
 * Tolère qu'une variable porte une valeur absente de la liste d'options de la tâche courante.
 */
@Component
public class LenientFormEnginePlugin extends AbstractProcessEnginePlugin {

    @Override
    public void preInit(ProcessEngineConfigurationImpl processEngineConfiguration) {
        LenientFormTypes lft = new LenientFormTypes();
        // Enregistre explicitement les types utilisés dans les formFields BPMN de prod.
        lft.addFormType(new StringFormType());
        lft.addFormType(new BooleanFormType());
        lft.addFormType(new DateFormType("yyyy-MM-dd"));
        processEngineConfiguration.setFormTypes(lft);
    }

    public static class LenientFormTypes extends FormTypes {

        @Override
        public AbstractFormFieldType parseFormPropertyType(Element formFieldElement, BpmnParse bpmnParse) {
            AbstractFormFieldType result = super.parseFormPropertyType(formFieldElement, bpmnParse);
            // Si c'est un EnumFormType standard, on le remplace par la version tolérante
            if (result instanceof EnumFormType && !(result instanceof LenientEnumFormType)) {
                return new LenientEnumFormType(((EnumFormType) result).getValues());
            }
            return result;
        }
    }
}
