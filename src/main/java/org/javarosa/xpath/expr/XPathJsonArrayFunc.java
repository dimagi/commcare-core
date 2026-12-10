package org.javarosa.xpath.expr;

import org.javarosa.core.model.condition.EvaluationContext;
import org.javarosa.core.model.instance.DataInstance;
import org.javarosa.xpath.XPathNodeset;
import org.javarosa.xpath.parser.XPathSyntaxException;

/**
 * json-array(value1, value2, ...): builds a JSON array. Values are encoded like json-object() values;
 * a nodeset argument contributes one element per node. Returns a JsonValue; use json-stringify() to get
 * a string.
 */
public class XPathJsonArrayFunc extends XPathFuncExpr {
    public static final String NAME = "json-array";
    // zero or more values
    private static final int EXPECTED_ARG_COUNT = -1;

    public XPathJsonArrayFunc() {
        name = NAME;
        expectedArgCount = EXPECTED_ARG_COUNT;
    }

    public XPathJsonArrayFunc(XPathExpression[] args) throws XPathSyntaxException {
        super(NAME, args, EXPECTED_ARG_COUNT, true);
    }

    @Override
    protected void validateArgCount() throws XPathSyntaxException {
    }

    @Override
    public Object evalBody(DataInstance model, EvaluationContext evalContext, Object[] evaluatedArgs) {
        StringBuilder sb = new StringBuilder("[");
        for (Object arg : evaluatedArgs) {
            Object[] values = arg instanceof XPathNodeset ? ((XPathNodeset)arg).toArgList() : new Object[]{arg};
            for (Object value : values) {
                if (sb.length() > 1) {
                    sb.append(',');
                }
                sb.append(JsonValue.encode(value));
            }
        }
        sb.append(']');
        return new JsonValue(sb.toString());
    }
}
