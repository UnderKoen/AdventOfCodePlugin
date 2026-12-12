package nl.underkoen.jetbrains.adventofcode.file;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.CredentialAttributesKt;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorLocation;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefCookie;
import nl.underkoen.jetbrains.adventofcode.general.Day;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.network.CefRequest;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class AOCFileEditor implements FileEditor, DumbAware {
    private static final Logger LOG = Logger.getInstance(AOCFileEditor.class);
    private static final String AOC_ORIGIN = "https://adventofcode.com";
    private final Day file;
    private final AOCFileEditorComponent component;
    private volatile boolean browserCreated;

    public AOCFileEditor(Day file) {
        this.file = file;
        component = new AOCFileEditorComponent(file);

        JBCefBrowser browser = component.getBrowser();
        browser.getJBCefClient().addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadStart(CefBrowser cefBrowser, CefFrame frame, CefRequest.TransitionType transitionType) {
                PropertiesComponent properties = PropertiesComponent.getInstance();
                float zoom = properties.getFloat("zoom", 0.0f);
                cefBrowser.setZoomLevel(zoom);
            }
        }, browser.getCefBrowser());

        CredentialAttributes credentialAttributes = createCredentialAttributes();
        String password = PasswordSafe.getInstance().getPassword(credentialAttributes);
        JBCefCookie session = password == null ? null : new JBCefCookie(
                "session",
                password,
                ".adventofcode.com",
                "/",
                true,
                false
        );
        browser.getJBCefClient().addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
            @Override
            public void onAfterCreated(CefBrowser cefBrowser) {
                browserCreated = true;
                if (session == null) return;

                ApplicationManager.getApplication().executeOnPooledThread(() -> {
                    try {
                        if (!browser.isDisposed()) {
                            browser.getJBCefCookieManager().setCookie(AOC_ORIGIN, session).get(5, TimeUnit.SECONDS);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException | TimeoutException | RuntimeException e) {
                        LOG.warn("Could not restore the Advent of Code session");
                    } finally {
                        SwingUtilities.invokeLater(() -> {
                            if (!browser.isDisposed()) {
                                browser.loadURL(component.getUrl());
                            }
                        });
                    }
                });
            }
        }, browser.getCefBrowser());
        if (session == null) {
            browser.loadURL(component.getUrl());
        }
    }

    @Override
    public @NotNull JComponent getComponent() {
        return component;
    }

    @Override
    public @Nullable JComponent getPreferredFocusedComponent() {
        return null;
    }

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) @NotNull String getName() {
        return "AdventOfCode";
    }

    @Override
    public void setState(@NotNull FileEditorState state) {

    }

    @Override
    public boolean isModified() {
        return false;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {

    }

    @Override
    public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {

    }

    @Override
    public @Nullable FileEditorLocation getCurrentLocation() {
        return null;
    }

    @Override
    public void dispose() {
        JBCefBrowser browser = component.getBrowser();
        try {
            if (!browserCreated) return;
            List<JBCefCookie> cookies = browser.getJBCefCookieManager().getCookies();
            if (cookies == null) return;

            for (JBCefCookie cookie : cookies) {
                if (".adventofcode.com".equals(cookie.getDomain()) && "session".equals(cookie.getName())) {
                    Credentials credentials = new Credentials("", cookie.getValue());
                    PasswordSafe.getInstance().set(createCredentialAttributes(), credentials);
                    break;
                }
            }
        } finally {
            browser.dispose();
        }
    }

    private static CredentialAttributes createCredentialAttributes() {
        return new CredentialAttributes(
                CredentialAttributesKt.generateServiceName("MySystem", "AdventOfCode")
        );
    }

    @Override
    public <T> @Nullable T getUserData(@NotNull Key<T> key) {
        return null;
    }

    @Override
    public <T> void putUserData(@NotNull Key<T> key, @Nullable T value) {

    }

    @Override
    public @Nullable VirtualFile getFile() {
        return file;
    }
}
