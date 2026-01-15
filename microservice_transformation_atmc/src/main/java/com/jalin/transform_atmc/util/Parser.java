package com.jalin.transform_atmc.util;

import lombok.extern.slf4j.Slf4j;
import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class Parser {

    /**
     * Evaluates an MVEL expression against a given data object.
     */
    public <T> boolean evaluateCondition(String expression, T dataObject) {
        return evaluateCondition(expression, dataObject, null);
    }

    /**
     * PERBAIKAN: Overloaded method dengan additional context
     */
    public <T> boolean evaluateCondition(String expression, T dataObject, Map<String, Object> additionalContext) {
        if (expression == null || expression.isBlank() || dataObject == null) {
            return false;
        }

        try {
            // Compile the expression for better performance on repeated evaluations
            Serializable compiled = MVEL.compileExpression(expression);

            // Create a context map from the data object's fields
            Map<String, Object> context = buildContextFromObject(dataObject);
            
            // PERBAIKAN: Tambahkan additional context jika ada
            if (additionalContext != null) {
                context.putAll(additionalContext);
            }
            
            // PERBAIKAN: Tambahkan default values untuk variables yang diperlukan
            addDefaultVariables(context);

            // Evaluate the compiled expression against the context
            Boolean result = MVEL.executeExpression(compiled, context, Boolean.class);
            log.debug("MVEL evaluation - Expression: '{}', Result: {}", expression, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Error evaluating MVEL expression: '{}'. Error: {}", expression, e.getMessage());
            return false;
        }
    }

    /**
     * PERBAIKAN: Tambahkan default values untuk variables yang umum digunakan dalam rules
     */
    private void addDefaultVariables(Map<String, Object> context) {
        // Default values untuk variables yang ada di rules tapi mungkin tidak ada di object
        String[] requiredVariables = {
            "$pcApproach", "$pcEnc", "$failureType", "$acquirer", "$issuer",
            "pcApproach", "pcEnc", "failureType", "acquirer", "issuer"
        };
        
        for (String var : requiredVariables) {
            if (!context.containsKey(var)) {
                if (var.startsWith("$")) {
                    context.put(var, ""); // String default untuk variables dengan $
                } else {
                    context.put(var, 0); // Numeric default untuk variables tanpa $
                }
                log.debug("Added default value for missing variable: {}", var);
            }
        }
    }

    /**
     * Creates a Map of variable names to their values from an object's fields.
     */
    private <T> Map<String, Object> buildContextFromObject(T dataObject) {
        Map<String, Object> context = new HashMap<>();
        
        // PERBAIKAN: Handle Avro generated classes secara khusus
        if (dataObject.getClass().getName().contains("avro")) {
            return buildContextFromAvroRecord(dataObject);
        }
        
        Field[] fields = dataObject.getClass().getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(dataObject);
                context.put(field.getName(), value);
                
                // PERBAIKAN: Juga tambahkan dengan $ prefix untuk compatibility
                context.put("$" + field.getName(), value);
                
            } catch (IllegalAccessException e) {
                log.warn("Could not access field '{}' on object of type {}", 
                        field.getName(), dataObject.getClass().getSimpleName());
            }
        }
        return context;
    }

    /**
     * PERBAIKAN: Method khusus untuk handle Avro generated records
     */
    private <T> Map<String, Object> buildContextFromAvroRecord(T avroRecord) {
        Map<String, Object> context = new HashMap<>();
        try {
            // Untuk Avro records, gunakan reflection untuk mendapatkan schema dan fields
            Class<?> avroClass = avroRecord.getClass();
            java.lang.reflect.Method getSchemaMethod = avroClass.getMethod("getSchema");
            org.apache.avro.Schema schema = (org.apache.avro.Schema) getSchemaMethod.invoke(avroRecord);
            
            for (org.apache.avro.Schema.Field field : schema.getFields()) {
                try {
                    java.lang.reflect.Method getter = avroClass.getMethod(
                        "get" + field.name().substring(0, 1).toUpperCase() + field.name().substring(1)
                    );
                    Object value = getter.invoke(avroRecord);
                    context.put(field.name(), value);
                    context.put("$" + field.name(), value); // Tambahkan dengan $ prefix
                    
                    // PERBAIKAN: Tambahkan juga dengan nama field dalam uppercase
                    context.put(field.name().toUpperCase(), value);
                    
                } catch (Exception e) {
                    log.debug("Could not access field '{}' from Avro record", field.name());
                }
            }
        } catch (Exception e) {
            log.warn("Failed to build context from Avro record: {}", e.getMessage());
        }
        return context;
    }
}