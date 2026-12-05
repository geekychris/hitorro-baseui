package com.hitorro.ui.tapestry;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.junit.Before;
import org.junit.Test;

public class ServletParametersTest {
    private ServletParameters params;

    private static HttpServletRequest request(Map<String, String[]> values) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                ServletParametersTest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getParameterNames":
                            return Collections.enumeration(values.keySet());
                        case "getParameterValues":
                            return values.get(args[0]);
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    @Before
    public void setUp() {
        Map<String, String[]> values = new LinkedHashMap<>();
        values.put("single", new String[] {"one"});
        values.put("multi", new String[] {"a", "b", "c"});
        values.put("num", new String[] {"42", "notanumber", "-7"});
        params = new ServletParameters(request(values));
    }

    @Test
    public void getValueCount() {
        assertEquals(0, params.getValueCount("missing"));
        assertEquals(1, params.getValueCount("single"));
        assertEquals(3, params.getValueCount("multi"));
    }

    @Test
    public void getValueStringDefaultsToFirstValueOrEmpty() {
        assertEquals("a", params.getValueString("multi"));
        assertEquals("", params.getValueString("missing"));
        assertEquals("dflt", params.getValueString("missing", "dflt"));
        assertEquals("one", params.getValueString("single", "dflt"));
    }

    @Test
    public void getValueStringByIndex() {
        assertEquals("b", params.getValueString("multi", 1, "x"));
        assertEquals("c", params.getValueString("multi", 2, "x"));
        assertEquals("x", params.getValueString("multi", 3, "x"));
        assertEquals("x", params.getValueString("multi", -1, "x"));
        assertEquals("x", params.getValueString("missing", 0, "x"));
    }

    @Test
    public void getValueInt() {
        assertEquals(42, params.getValueInt("num", 0, -1));
        assertEquals(-7, params.getValueInt("num", 2, -1));
        assertEquals(99, params.getValueInt("num", 1, 99));   // not numeric
        assertEquals(99, params.getValueInt("num", 5, 99));   // bad index
        assertEquals(99, params.getValueInt("missing", 0, 99));
    }

    @Test
    public void emptyRequest() {
        ServletParameters empty = new ServletParameters(request(new LinkedHashMap<>()));
        assertEquals(0, empty.getValueCount("anything"));
        assertEquals("", empty.getValueString("anything"));
    }
}
