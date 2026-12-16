package org.javarosa.xpath.expr;

import org.json.JSONObject;

/**
 * Encoded JSON produced by json-object() or json-array(). Deliberately not a String or IExprDataType,
 * so it can be nested inside another json-object()/json-array() without being escaped, and fails loudly
 * in any string context unless converted with json-stringify().
 */
public class JsonValue {
    private final String json;

    public JsonValue(String json) {
        this.json = json;
    }

    public String getJson() {
        return json;
    }

    /**
     * Encodes an XPath value as JSON: nested JsonValues as-is, numbers and booleans as JSON
     * numbers/booleans (NaN/Infinity as null), everything else as a JSON string.
     */
    static String encode(Object value) {
        value = FunctionUtils.unpack(value);
        if (value instanceof JsonValue) {
            return ((JsonValue)value).getJson();
        } else if (value instanceof Boolean) {
            return value.toString();
        } else if (value instanceof Double) {
            double d = (Double)value;
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                return "null";
            }
            // numberToString switches to scientific notation from 10^7 on the JVM; whole numbers
            // up to 2^53 are exact in a double, so write them as plain integers
            if (d == Math.rint(d) && Math.abs(d) <= 0x1p53) {
                return Long.toString((long)d);
            }
            return JSONObject.numberToString(d);
        }
        return JSONObject.quote(FunctionUtils.toString(value));
    }
}
