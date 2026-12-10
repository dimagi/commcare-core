package org.javarosa.xpath.expr;

import org.javarosa.core.model.condition.EvaluationContext;
import org.javarosa.core.model.instance.DataInstance;
import org.javarosa.xpath.XPathArityException;
import org.javarosa.xpath.parser.XPathSyntaxException;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * json-object(key1, value1, key2, value2, ...): builds a JSON object, preserving key order.
 * Numbers and booleans become JSON numbers/booleans, nested json-object() results become nested
 * objects, everything else becomes a JSON string. Returns a JsonValue; use json-stringify() to get a string.
 */
public class XPathJsonObjectFunc extends XPathFuncExpr {
    public static final String NAME = "json-object";
    // zero or more key/value pairs
    private static final int EXPECTED_ARG_COUNT = -1;

    public XPathJsonObjectFunc() {
        name = NAME;
        expectedArgCount = EXPECTED_ARG_COUNT;
    }

    public XPathJsonObjectFunc(XPathExpression[] args) throws XPathSyntaxException {
        super(NAME, args, EXPECTED_ARG_COUNT, true);
    }

    @Override
    protected void validateArgCount() throws XPathSyntaxException {
        if (args.length % 2 != 0) {
            throw new XPathArityException(name, "an even number of arguments (key/value pairs)", args.length);
        }
    }

    @Override
    public Object evalBody(DataInstance model, EvaluationContext evalContext, Object[] evaluatedArgs) {
        Map<String, String> entries = new LinkedHashMap<>();
        for (int i = 0; i < evaluatedArgs.length; i += 2) {
            entries.put(FunctionUtils.toString(evaluatedArgs[i]), JsonValue.encode(evaluatedArgs[i + 1]));
        }
        StringBuilder sb = new StringBuilder("{");
        for (Map.Entry<String, String> e : entries.entrySet()) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append(JSONObject.quote(e.getKey())).append(':').append(e.getValue());
        }
        sb.append('}');
        return new JsonValue(sb.toString());
    }
}
