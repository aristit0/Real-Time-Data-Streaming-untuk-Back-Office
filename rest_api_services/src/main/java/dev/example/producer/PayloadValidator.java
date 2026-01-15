package dev.example.producer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class PayloadValidator {

    private static final ObjectMapper M = new ObjectMapper();

    /** Hasil validasi: valid?, JSON (mungkin ditambah summary minimal), dan daftar kode error */
    public record Result(boolean valid, String enrichedJson, List<String> codes) {}

    /**
     * Flags-only:
     *  - INVALID jika payload sudah mengandung validation_summary.is_valid=false
     *    atau ada field di tieredData.fields.* dengan error_flag=true
     *  - VALID selain itu (tanpa cek format sama sekali)
     *  - Tidak mengubah payload selain memastikan ada validation_summary minimal.
     */
    public static Result validateByFlagsOnly(String json) {
        try {
            JsonNode rootNode = M.readTree(json);

            boolean invalid = false;
            List<String> codes = new ArrayList<>();

            // 1) Hormati validation_summary dari upstream jika ada
            JsonNode vs = rootNode.path("validation_summary");
            if (vs.isObject()) {
                boolean markedInvalid = !vs.path("is_valid").asBoolean(true);
                if (markedInvalid) {
                    invalid = true;
                    JsonNode arr = vs.path("error_codes");
                    if (arr.isArray()) {
                        for (JsonNode n : arr) {
                            if (n.isTextual()) {
                                codes.add(n.asText());
                            }
                        }
                    }
                }
            }

            // 2) Scan tieredData.fields.* untuk error_flag=true
            JsonNode fieldsNode = rootNode.path("tieredData").path("fields");
            if (fieldsNode.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> it = fieldsNode.fields();
                while (it.hasNext()) {
                    Map.Entry<String, JsonNode> e = it.next();
                    JsonNode fieldNode = e.getValue();
                    if (fieldNode.isObject()) {
                        boolean flagged = fieldNode.path("error_flag").asBoolean(false);
                        if (flagged) {
                            invalid = true;
                            String code = fieldNode.path("error_detail").path("code").asText("FIELD_ERROR");
                            codes.add(code);
                        }
                    }
                }
            }

            // 3) Pastikan ada validation_summary minimal
            ObjectNode rootObj = rootNode.isObject() ? (ObjectNode) rootNode : M.createObjectNode();
            ObjectNode summary = rootObj.with("validation_summary");
            summary.put("is_valid", !invalid);

            // error_codes (gabungkan yang baru jika belum ada)
            ArrayNode arr = summary.withArray("error_codes");
            if (!codes.isEmpty()) {
                // kumpulkan yang sudah ada
                List<String> existing = new ArrayList<>();
                for (JsonNode n : arr) {
                    if (n.isTextual()) existing.add(n.asText());
                }
                // tambahkan unik
                for (String c : codes) {
                    if (!existing.contains(c)) arr.add(c);
                }
            }

            summary.put("total_issues", arr.size());
            summary.put("checked_at", OffsetDateTime.now().toString());
            summary.put("validator_version", "flags-only-1.0.0");

            String out = rootObj.toString();
            return new Result(!invalid, out, codes);

        } catch (Exception e) {
            // JSON tidak bisa diparse → invalid, bungkus minimal
            ObjectNode root = M.createObjectNode();
            ObjectNode summary = root.with("validation_summary");
            summary.put("is_valid", false);
            summary.put("total_issues", 1);
            ArrayNode arr = summary.putArray("error_codes");
            arr.add("JSON_PARSE_ERROR");
            summary.put("checked_at", OffsetDateTime.now().toString());
            summary.put("validator_version", "flags-only-1.0.0");
            root.put("raw_text", json);
            return new Result(false, root.toString(), List.of("JSON_PARSE_ERROR"));
        }
    }
}