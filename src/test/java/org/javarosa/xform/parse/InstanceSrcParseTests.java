package org.javarosa.xform.parse;

import org.javarosa.core.model.FormDef;
import org.javarosa.core.model.instance.DataInstance;
import org.javarosa.core.model.instance.FormInstance;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

public class InstanceSrcParseTests {

    private static final String FORM_TEMPLATE =
            "<h:html xmlns:h=\"http://www.w3.org/1999/xhtml\" xmlns=\"http://www.w3.org/2002/xforms\">"
                    + "<h:head><h:title>Instance src</h:title><model>"
                    + "<instance><data xmlns=\"http://example.org/form\"><q/></data></instance>"
                    + "<instance id=\"casedb\" src=\"jr://instance/casedb\"/>"
                    + "<instance id=\"commcaresession\" src=\"jr://instance/session\">%s</instance>"
                    + "<bind nodeset=\"/data/q\" type=\"xsd:string\"/>"
                    + "</model></h:head>"
                    + "<h:body><input ref=\"/data/q\"><label>Q</label></input></h:body></h:html>";

    private static void parse(String instanceBody) throws IOException {
        parseForm(String.format(FORM_TEMPLATE, instanceBody));
    }

    private static FormDef parseForm(String form) throws IOException {
        return new XFormParser(new StringReader(form)).parse();
    }

    @Test
    public void srcInstanceWithEmptyBodyParses() throws IOException {
        parse("");
    }

    @Test
    public void srcInstanceWithWhitespaceBodyParses() throws IOException {
        parse("\n    \t  ");
    }

    @Test
    public void srcInstanceWithTextBodyIsRejected() throws IOException {
        assertRejected("stray text");
    }

    @Test
    public void srcInstanceWithElementBodyIsRejected() throws IOException {
        assertRejected("<session/>");
    }

    @Test
    public void srcInstanceWithIndentedElementBodyIsRejected() throws IOException {
        assertRejected("\n    <session><data/></session>\n");
    }

    @Test
    public void srcOnEmptyChildElementIsInlineData() throws IOException {
        assertInline("<d src=\"jr://fixture/f\"/>");
    }

    @Test
    public void srcOnChildElementWithBodyIsInlineData() throws IOException {
        assertInline("<d src=\"jr://fixture/f\"><i>1</i></d>");
    }

    private static void assertInline(String instanceBody) throws IOException {
        String inlineInstance = "<instance id=\"inline\">" + instanceBody + "</instance><bind ";
        FormDef form = parseForm(String.format(FORM_TEMPLATE, "").replace("<bind ", inlineInstance));
        DataInstance instance = form.getNonMainInstance("inline");
        Assert.assertTrue(String.valueOf(instance), instance instanceof FormInstance);
        Assert.assertEquals("d", instance.getRoot().getName());
    }

    private static void assertRejected(String instanceBody) throws IOException {
        try {
            parse(instanceBody);
            Assert.fail("Expected an XFormParseException for body: " + instanceBody);
        } catch (XFormParseException e) {
            Assert.assertTrue(e.getMessage(), e.getMessage().contains("contains both a src and a body"));
        }
    }
}
