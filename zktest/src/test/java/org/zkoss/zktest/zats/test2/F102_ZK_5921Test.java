/* F102_ZK_5921Test.java

        Purpose:
                
        Description:
                
        History:
                Mon Apr 14 17:07:08 CST 2025, Created by jamson

Copyright (C) 2025 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

// IceBlue-only: ZK-5921 colours the header/body/footer containers apart from their cells; Marble keeps one surface (design-decisions.md §8).
@Tag("IceBlueOnly")
public class F102_ZK_5921Test extends WebDriverTestCase {
    
    @Test
    public void test() {
        connect();
        
        // listbox
        Assertions.assertNotEquals(
                jq(".z-listbox-header").css("background-color"),
                jq(".z-listheader").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-listbox").css("background-color"),
                jq(".z-listcell").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-listbox-footer").css("background-color"),
                jq(".z-listfooter").css("background-color")
        );
        Assertions.assertEquals("none", jq(".z-listbox-footer").css("border-top").split(" ")[1]);
        Assertions.assertNotEquals("none", jq(".z-listfooter").css("border-top").split(" ")[1]);
        
        // grid
        Assertions.assertNotEquals(
                jq(".z-grid-header").css("background-color"),
                jq(".z-column").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-grid").css("background-color"),
                jq(".z-cell").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-grid-footer").css("background-color"),
                jq(".z-footer").css("background-color")
        );
        Assertions.assertEquals("none", jq(".z-grid-footer").css("border-top").split(" ")[1]);
        Assertions.assertNotEquals("none", jq(".z-footer").css("border-top").split(" ")[1]);
        
        // tree
        Assertions.assertNotEquals(
                jq(".z-tree-header").css("background-color"),
                jq(".z-treecol").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-tree").css("background-color"),
                jq(".z-treecell").css("background-color")
        );
        Assertions.assertNotEquals(
                jq(".z-tree-footer").css("background-color"),
                jq(".z-treefooter").css("background-color")
        );
        Assertions.assertEquals("none", jq(".z-tree-footer").css("border-top").split(" ")[1]);
        Assertions.assertNotEquals("none", jq(".z-treefooter").css("border-top").split(" ")[1]);
    }
}
