package nl.underkoen.jetbrains.adventofcode.file;

import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionPlaces;
import com.intellij.openapi.actionSystem.ActionToolbar;
import com.intellij.ui.jcef.JBCefBrowser;
import nl.underkoen.jetbrains.adventofcode.general.Day;

import javax.swing.*;
import java.awt.*;

public class AOCFileEditorComponent extends JPanel {
    private final Day file;
    private final JBCefBrowser browser;

    public AOCFileEditorComponent(Day file) {
        super(new BorderLayout());

        this.file = file;
        browser = new JBCefBrowser();

        ActionToolbar toolbar = ActionManager.getInstance().createActionToolbar(ActionPlaces.EDITOR_TOOLBAR, (ActionGroup) ActionManager.getInstance().getAction("aoc-challenge"), true);
        toolbar.setTargetComponent(this);

        add(toolbar.getComponent(), BorderLayout.NORTH);
        add(browser.getComponent(), BorderLayout.CENTER);
    }

    public Day getFile() {
        return file;
    }

    public JBCefBrowser getBrowser() {
        return browser;
    }

    public String getUrl() {
        return String.format("https://adventofcode.com/%s/day/%s", file.getYear().getYear(), file.getDay());
    }
}
