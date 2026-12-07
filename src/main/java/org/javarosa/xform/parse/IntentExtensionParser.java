package org.javarosa.xform.parse;

import org.javarosa.core.model.FormDef;
import org.javarosa.core.model.IntentCallout;
import org.javarosa.core.model.IntentCalloutExtensions;
import org.javarosa.core.model.instance.TreeReference;
import org.javarosa.model.xform.XPathReference;
import org.javarosa.xpath.XPathParseTool;
import org.javarosa.xpath.expr.XPathExpression;
import org.javarosa.xpath.parser.XPathSyntaxException;
import org.kxml2.kdom.Element;

import java.util.Hashtable;
import java.util.Vector;

/**
 * Parses <code>odkx:intent</code> elements (Android app callouts) into {@link IntentCallout}s.
 *
 * Copied from commcare-android's
 * <code>org.commcare.engine.extensions.IntentExtensionParser</code>. Register it with
 * <code>XFormParser.registerHandler("intent", new IntentExtensionParser())</code>.
 */
public class IntentExtensionParser implements IElementHandler {

    private static final String RESPONSE = "response";
    private static final String EXTRA = "extra";

    @Override
    public void handle(XFormParser p, Element e, Object parent) {
        if (!(parent instanceof FormDef)) {
            throw new RuntimeException("Intent extension improperly registered.");
        }
        FormDef form = (FormDef)parent;

        String id = e.getAttributeValue(null, "id");
        String className = e.getAttributeValue(null, "class");

        String component = e.getAttributeValue(null, "component");
        String type = e.getAttributeValue(null, "type");
        String data = e.getAttributeValue(null, "data");

        String appearance = e.getAttributeValue(null, "appearance");

        String getButtonLabel = e.getAttributeValue(null, "button-label");
        String updateButtonLabel = e.getAttributeValue(null, "update-button-label");

        Hashtable<String, XPathExpression> extras = new Hashtable<>();
        Hashtable<String, Vector<TreeReference>> response = new Hashtable<>();

        for (int i = 0; i < e.getChildCount(); ++i) {
            if (e.getType(i) == Element.ELEMENT) {
                Element child = (Element)e.getChild(i);
                try {
                    if (child.getName().equals(EXTRA)) {
                        String key = child.getAttributeValue(null, "key");
                        String ref = child.getAttributeValue(null, "ref");
                        XPathExpression expr = XPathParseTool.parseXPath(ref);

                        extras.put(key, expr);

                    } else if (child.getName().equals(RESPONSE)) {
                        String key = child.getAttributeValue(null, "key");
                        String ref = child.getAttributeValue(null, "ref");
                        if (response.get(key) == null) {
                            response.put(key, new Vector<TreeReference>());
                        }
                        response.get(key).add(new XPathReference(ref).getReference());

                    }
                } catch (XPathSyntaxException xptm) {
                    throw new XFormParseException("Error parsing Intent Extra: " + xptm.getMessage(), e);
                }
            }
        }

        final IntentCallout parsedIntentCallout =
                new IntentCallout(className, extras, response, type, component, data, getButtonLabel, updateButtonLabel, appearance);
        form.getExtension(IntentCalloutExtensions.class).registerIntent(id, parsedIntentCallout);
    }
}
