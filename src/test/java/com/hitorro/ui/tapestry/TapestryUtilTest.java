package com.hitorro.ui.tapestry;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import ht.TopPage;
import ht.a.MidPage;
import ht.a.b.DeepPage;
import org.junit.Test;

public class TapestryUtilTest {
    @Test
    public void pageNameStripsHtRoot() {
        assertEquals("a/b/DeepPage", TapestryUtil.pageName(DeepPage.class));
        assertEquals("TopPage", TapestryUtil.pageName(TopPage.class));
    }

    @Test
    public void pageNameKeepsNonHtClassPath() {
        assertEquals("java/lang/String", TapestryUtil.pageName(String.class));
    }

    @Test
    public void getHiTorroClass() {
        assertEquals(DeepPage.class, TapestryUtil.getHiTorroClass(DeepPage.class));
        assertEquals(DeepPage.class, TapestryUtil.getHiTorroClass(NonHtSubPage.class));
        assertNull(TapestryUtil.getHiTorroClass(String.class));
        assertNull(TapestryUtil.getHiTorroClass(null));
    }

    @Test
    public void getRelativeUrlToRootCountsPackageDepth() {
        assertEquals("", TapestryUtil.getRelativeUrlToRoot(TopPage.class).toString());
        assertEquals("../", TapestryUtil.getRelativeUrlToRoot(MidPage.class).toString());
        assertEquals("../../", TapestryUtil.getRelativeUrlToRoot(DeepPage.class).toString());
        // a subclass is resolved through its nearest ht.* class
        assertEquals("../../", TapestryUtil.getRelativeUrlToRoot(NonHtSubPage.class).toString());
    }

    @Test
    public void getRelativeUrl() {
        assertEquals("../../TopPage", TapestryUtil.getRelativeUrl(DeepPage.class, TopPage.class));
        assertEquals("../a/MidPage", TapestryUtil.getRelativeUrl(MidPage.class, MidPage.class));
        assertEquals("../a/b/DeepPage", TapestryUtil.getRelativeUrl(MidPage.class, DeepPage.class));
    }
}
