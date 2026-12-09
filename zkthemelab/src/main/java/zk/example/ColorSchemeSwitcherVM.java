package zk.example;

import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zul.theme.MarbleColorScheme;

public class ColorSchemeSwitcherVM {

    private String currentScheme;

    @Init
    public void init() {
        currentScheme = MarbleColorScheme.getScheme().token();
    }

    public String getCurrentScheme() {
        return currentScheme;
    }

    @Command
    @NotifyChange("currentScheme")
    public void switchScheme(@BindingParam("scheme") String scheme) {
        MarbleColorScheme.Scheme target;
        try {
            target = MarbleColorScheme.Scheme.valueOf(scheme.toUpperCase());
        } catch (IllegalArgumentException e) {
            target = MarbleColorScheme.Scheme.LIGHT;
        }
        this.currentScheme = target.token();
        MarbleColorScheme.apply(target);
    }
}
