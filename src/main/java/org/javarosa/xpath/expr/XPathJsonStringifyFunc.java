package org.javarosa.xpath.expr;

import org.javarosa.core.model.condition.EvaluationContext;
import org.javarosa.core.model.instance.DataInstance;
import org.javarosa.xpath.XPathTypeMismatchException;
import org.javarosa.xpath.parser.XPathSyntaxException;

/**
 * json-stringify(json-object(...)): converts the result of json-object() or json-array() into its JSON string.
 */
public class XPathJsonStringifyFunc extends XPathFuncExpr {
    public static final String NAME = "json-stringify";
    private static final int EXPECTED_ARG_COUNT = 1;

    public XPathJsonStringifyFunc() {
        name = NAME;
        expectedArgCount = EXPECTED_ARG_COUNT;
    }

    public XPathJsonStringifyFunc(XPathExpression[] args) throws XPathSyntaxException {
        super(NAME, args, EXPECTED_ARG_COUNT, true);
    }

    @Override
    public Object evalBody(DataInstance model, EvaluationContext evalContext, Object[] evaluatedArgs) {
        Object value = FunctionUtils.unpack(evaluatedArgs[0]);
        if (!(value instanceof JsonValue)) {
            throw new XPathTypeMismatchException(NAME + " expects the result of json-object() or json-array()");
        }
        return ((JsonValue)value).getJson();
    }
}
