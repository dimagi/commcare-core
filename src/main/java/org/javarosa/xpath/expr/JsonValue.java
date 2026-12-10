package org.javarosa.xpath.expr;

import org.json.JSONObject;
import org.json.JSONString;

/**
 * Encoded JSON produced by json-object() or json-array(). Deliberately not a String or IExprDataType,
 * so it can be nested inside another json-object()/json-array() without being escaped, and fails loudly
 * in any string context unless converted with json-stringify().
 */
public class JsonValue implements JSONString {
    private final String json;

    public JsonValue(String json) {
        this.json = json;
    }

    public String getJson() {
        return json;
    }

    @Override
    public String toJSONString() {
        return json;
    }

    /**
     * Converts an XPath value into something JSONStringer.value() writes correctly: nested JsonValues
     * as raw JSON, numbers and booleans as-is (NaN/Infinity as null), everything else as a string.
     */
    static Object toJsonValue(Object value) {
        value = FunctionUtils.unpack(value);
        if (value instanceof JsonValue || value instanceof Boolean) {
            return value;
        } else if (value instanceof Double) {
            double d = (Double)value;
            return Double.isNaN(d) || Double.isInfinite(d) ? JSONObject.NULL : value;
        }
        return FunctionUtils.toString(value);
    }
}
