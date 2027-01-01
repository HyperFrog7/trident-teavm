/*
 *  Copyright 2025 Alexey Andreev.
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
package org.teavm.classlib.java.nio.file.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import org.teavm.classlib.java.net.TURI;
import org.teavm.classlib.java.nio.file.TAccessMode;
import org.teavm.classlib.java.nio.file.TCopyOption;
import org.teavm.classlib.java.nio.file.TDirectoryStream;
import org.teavm.classlib.java.nio.file.TFileSystem;
import org.teavm.classlib.java.nio.file.TLinkOption;
import org.teavm.classlib.java.nio.file.TOpenOption;
import org.teavm.classlib.java.nio.file.TPath;
import org.teavm.classlib.java.nio.file.attribute.TBasicFileAttributes;
import org.teavm.classlib.java.nio.file.attribute.TFileAttribute;
import org.teavm.classlib.java.nio.file.spi.TFileSystemProvider;

/** Presence of the jar scheme; browser builds have no zip filesystem backing it. */
public final class TJarFileSystemProvider extends TFileSystemProvider {
    public static final TJarFileSystemProvider INSTANCE = new TJarFileSystemProvider();

    private TJarFileSystemProvider() {
    }

    @Override
    public String getScheme() {
        return "jar";
    }

    @Override
    public TFileSystem newFileSystem(TURI uri, Map<String, ?> env) throws IOException {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public TFileSystem getFileSystem(TURI uri) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public TPath getPath(TURI uri) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public TFileSystem newFileSystem(TPath path, Map<String, ?> env) throws IOException {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public InputStream newInputStream(TPath path, TOpenOption... options) throws IOException {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public OutputStream newOutputStream(TPath path, TOpenOption... options) throws IOException {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public TDirectoryStream<TPath> newDirectoryStream(TPath dir, TDirectoryStream.Filter<? super TPath> filter) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public void createDirectory(TPath dir, TFileAttribute<?>... attrs) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public void delete(TPath path) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public void copy(TPath source, TPath target, TCopyOption... options) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public void move(TPath source, TPath target, TCopyOption... options) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public boolean isSameFile(TPath path, TPath path2) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public boolean isHidden(TPath path) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public void checkAccess(TPath path, TAccessMode... modes) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }

    @Override
    public <A extends TBasicFileAttributes> A readAttributes(TPath path, Class<A> type, TLinkOption... options) {
        throw new UnsupportedOperationException("jar filesystem unavailable");
    }
}
