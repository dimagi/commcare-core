package org.javarosa.xform.parse;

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
        new XFormParser(new StringReader(String.format(FORM_TEMPLATE, instanceBody))).parse();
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

    private static void assertRejected(String instanceBody) throws IOException {
        try {
            parse(instanceBody);
            Assert.fail("Expected an XFormParseException for body: " + instanceBody);
        } catch (XFormParseException e) {
            Assert.assertTrue(e.getMessage(), e.getMessage().contains("contains both a src and a body"));
        }
    }
}
