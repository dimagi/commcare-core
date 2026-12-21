package org.javarosa.core.model.test;

import org.javarosa.core.api.ClassNameHasher;
import org.javarosa.core.model.FormDef;
import org.javarosa.core.model.IntentCallout;
import org.javarosa.core.model.IntentCalloutExtensions;
import org.javarosa.core.model.data.StringData;
import org.javarosa.core.test.FormParseInit;
import org.javarosa.core.util.externalizable.ExtUtil;
import org.javarosa.core.util.externalizable.LivePrototypeFactory;
import org.javarosa.core.util.externalizable.PrototypeFactory;
import org.javarosa.form.api.FormEntryController;
import org.javarosa.xform.parse.IntentExtensionParser;
import org.javarosa.xform.parse.XFormParser;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

/**
 * Tests for IntentExtensionParser and IntentCallout
 */
public class IntentCalloutTest {

    private static final String FORM = "/xform_tests/intent_callout.xml";

    @BeforeClass
    public static void registerParser() {
        XFormParser.registerHandler("intent", new IntentExtensionParser());
    }

    private static IntentCallout getCallout(FormDef formDef) {
        return formDef.getExtension(IntentCalloutExtensions.class).getIntent("render");
    }

    private static Map<String, String> evaluateExtras(FormDef formDef) {
        return getCallout(formDef).evaluateExtras(formDef.getEvaluationContext());
    }

    @Test
    public void testCalloutIsParsed() {
        IntentCallout callout = getCallout(new FormParseInit(FORM).getFormDef());

        assertEquals("render-document", callout.getClassName());
        assertEquals("Print", callout.getButtonLabel());
        assertEquals("Print again", callout.getUpdateButtonLabel());
    }

    @Test
    public void testExtrasAreEvaluated() {
        assertEquals("Hello Alice", evaluateExtras(new FormParseInit(FORM).getFormDef()).get("greeting"));
    }

    @Test
    public void testEmptyExtrasAreLeftOut() {
        assertFalse(evaluateExtras(new FormParseInit(FORM).getFormDef()).containsKey("blank"));
    }

    @Test
    public void testExtrasFollowAnswers() {
        FormParseInit fpi = new FormParseInit(FORM);
        FormEntryController controller = fpi.getFormEntryController();
        controller.stepToNextEvent();
        controller.answerQuestion(new StringData("Bob"));

        assertEquals("Hello Bob", evaluateExtras(fpi.getFormDef()).get("greeting"));
    }

    @Test
    public void testUnknownCalloutIsAnError() {
        FormDef formDef = new FormParseInit(FORM).getFormDef();

        assertThrows(IllegalArgumentException.class,
                () -> formDef.getExtension(IntentCalloutExtensions.class).getIntent("nope"));
    }

    @Test
    public void testCalloutSurvivesSerialization() throws Exception {
        // Records the classes it hashes, so they can be deserialized
        LivePrototypeFactory prototypes = new LivePrototypeFactory();
        try {
            FormDef formDef = new FormParseInit(FORM).getFormDef();

            FormDef copy = (FormDef)ExtUtil.deserialize(ExtUtil.serialize(formDef), FormDef.class, prototypes);

            assertEquals("render-document", getCallout(copy).getClassName());
            assertEquals("Hello Alice", evaluateExtras(copy).get("greeting"));
        } finally {
            PrototypeFactory.setStaticHasher(new ClassNameHasher());
        }
    }

    @Test
    public void testCalloutId() {
        assertEquals("render", IntentCallout.getCalloutId("intent:render"));
        assertNull(IntentCallout.getCalloutId("numeric"));
        assertNull(IntentCallout.getCalloutId(null));
    }
}
