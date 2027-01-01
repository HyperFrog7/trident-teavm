/*
 *  Copyright 2026 Trident contributors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.classlib.java.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.net.URI;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.teavm.junit.TeaVMTestRunner;

@RunWith(TeaVMTestRunner.class)
public class URITest {
    @Test
    public void parsesHostsLikeJdk() throws Exception {
        assertEquals("example.com", new URI("http://example.com/").getHost());
        assertEquals("example.com.", new URI("http://example.com./").getHost());
        assertNull(new URI("http://example.com../").getHost());
        assertNull(new URI("http://a..b/").getHost());
        assertNull(new URI("http://foo.123./").getHost());
        assertNull(new URI("http://foo.123/").getHost());
        assertEquals("1.2.3.4", new URI("http://1.2.3.4/").getHost());
    }
}
