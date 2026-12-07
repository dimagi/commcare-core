package org.javarosa.core.model;

import org.javarosa.core.util.externalizable.DeserializationException;
import org.javarosa.core.util.externalizable.ExtUtil;
import org.javarosa.core.util.externalizable.ExtWrapMap;
import org.javarosa.core.util.externalizable.PrototypeFactory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Hashtable;

/**
 * The intent callouts of a form, by ID, stored on its FormDef.
 *
 * The callout part of commcare-android's
 * <code>org.commcare.android.javarosa.AndroidXFormExtensions</code>.
 */
public class IntentCalloutExtensions implements XFormExtension {
    private Hashtable<String, IntentCallout> intents = new Hashtable<>();

    public IntentCalloutExtensions() {
    }

    public void registerIntent(String id, IntentCallout callout) {
        intents.put(id, callout);
    }

    public IntentCallout getIntent(String id) {
        IntentCallout callout = intents.get(id);
        if (callout == null) {
            throw new IllegalArgumentException("No registered intent callout for id : " + id);
        }
        return callout;
    }

    @Override
    public void readExternal(DataInputStream in, PrototypeFactory pf) throws IOException, DeserializationException {
        intents = (Hashtable<String, IntentCallout>)ExtUtil.read(in, new ExtWrapMap(String.class, IntentCallout.class), pf);
    }

    @Override
    public void writeExternal(DataOutputStream out) throws IOException {
        ExtUtil.write(out, new ExtWrapMap(intents));
    }
}
