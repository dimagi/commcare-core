package org.javarosa.core.model;

import org.javarosa.core.model.condition.EvaluationContext;
import org.javarosa.core.model.instance.TreeReference;
import org.javarosa.core.util.externalizable.DeserializationException;
import org.javarosa.core.util.externalizable.ExtUtil;
import org.javarosa.core.util.externalizable.ExtWrapList;
import org.javarosa.core.util.externalizable.ExtWrapMap;
import org.javarosa.core.util.externalizable.ExtWrapMapPoly;
import org.javarosa.core.util.externalizable.ExtWrapNullable;
import org.javarosa.core.util.externalizable.Externalizable;
import org.javarosa.core.util.externalizable.PrototypeFactory;
import org.javarosa.xpath.expr.FunctionUtils;
import org.javarosa.xpath.expr.XPathExpression;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;

/**
 * An <code>odkx:intent</code> callout (Android app callout): the extras it sends and where its
 * responses go. A question uses it with the appearance <code>intent:&lt;id&gt;</code>.
 *
 * The platform-neutral part of commcare-android's
 * <code>org.commcare.android.javarosa.IntentCallout</code>. Fields and serialization are
 * unchanged; building the Android Intent and handling responses are left out.
 */
public class IntentCallout implements Externalizable {
    private String className;
    private Hashtable<String, XPathExpression> refs;

    private Hashtable<String, Vector<TreeReference>> responseToRefMap;

    private String type;
    private String component;
    private String data;
    private String buttonLabel;
    private String updateButtonLabel;
    private String appearance;

    private static final String APPEARANCE_PREFIX = "intent:";

    public IntentCallout() {
        // for serialization
    }

    /**
     * @return the ID of the callout that a question with this appearance uses, or null if the
     * question is not a callout
     */
    public static String getCalloutId(String appearance) {
        if (appearance == null || !appearance.startsWith(APPEARANCE_PREFIX)) {
            return null;
        }
        return appearance.substring(APPEARANCE_PREFIX.length());
    }

    /**
     * @param buttonLabel       Intent callout button text for initially calling the intent.
     * @param updateButtonLabel Intent callout button text for re-calling the intent to update the answer
     * @param appearance        if 'quick' then intent is automatically called when question is shown, and advanced when intent answer is received
     */
    public IntentCallout(String className, Hashtable<String, XPathExpression> refs,
                         Hashtable<String, Vector<TreeReference>> responseToRefMap, String type,
                         String component, String data, String buttonLabel,
                         String updateButtonLabel, String appearance) {
        this.className = className;
        this.refs = refs;
        this.responseToRefMap = responseToRefMap;
        this.type = type;
        this.component = component;
        this.data = data;
        this.buttonLabel = buttonLabel;
        this.updateButtonLabel = updateButtonLabel;
        this.appearance = appearance;
    }

    /**
     * The extras evaluated in {@code ec}. As on Android, empty values are left out.
     */
    public Map<String, String> evaluateExtras(EvaluationContext ec) {
        Map<String, String> extras = new LinkedHashMap<>();
        if (refs != null) {
            for (Enumeration<String> en = refs.keys(); en.hasMoreElements(); ) {
                String key = en.nextElement();
                String extraVal = FunctionUtils.toString(refs.get(key).eval(ec));
                if (extraVal != null && !"".equals(extraVal)) {
                    extras.put(key, extraVal);
                }
            }
        }
        return extras;
    }

    @Override
    public void readExternal(DataInputStream in, PrototypeFactory pf) throws IOException, DeserializationException {
        className = ExtUtil.readString(in);
        refs = (Hashtable<String, XPathExpression>)ExtUtil.read(in, new ExtWrapMapPoly(String.class, true), pf);
        responseToRefMap = (Hashtable<String, Vector<TreeReference>>)ExtUtil.read(in, new ExtWrapMap(String.class, new ExtWrapList(TreeReference.class)), pf);
        appearance = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
        component = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
        buttonLabel = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
        updateButtonLabel = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
        type = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
        data = (String)ExtUtil.read(in, new ExtWrapNullable(String.class), pf);
    }

    @Override
    public void writeExternal(DataOutputStream out) throws IOException {
        ExtUtil.writeString(out, className);
        ExtUtil.write(out, new ExtWrapMapPoly(refs));
        ExtUtil.write(out, new ExtWrapMap(responseToRefMap, new ExtWrapList()));
        ExtUtil.write(out, new ExtWrapNullable(appearance));
        ExtUtil.write(out, new ExtWrapNullable(component));
        ExtUtil.write(out, new ExtWrapNullable(buttonLabel));
        ExtUtil.write(out, new ExtWrapNullable(updateButtonLabel));
        ExtUtil.write(out, new ExtWrapNullable(type));
        ExtUtil.write(out, new ExtWrapNullable(data));
    }

    public String getClassName() {
        return className;
    }

    public Hashtable<String, XPathExpression> getRefs() {
        return refs;
    }

    public Hashtable<String, Vector<TreeReference>> getResponseToRefMap() {
        return responseToRefMap;
    }

    public String getType() {
        return type;
    }

    public String getComponent() {
        return component;
    }

    public String getData() {
        return data;
    }

    public String getButtonLabel() {
        return buttonLabel;
    }

    public String getUpdateButtonLabel() {
        return updateButtonLabel;
    }

    public String getAppearance() {
        return appearance;
    }
}
