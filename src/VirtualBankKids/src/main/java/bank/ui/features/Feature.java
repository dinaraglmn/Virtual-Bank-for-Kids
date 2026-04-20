package bank.ui.features;

import javafx.scene.Node;

public interface Feature {
    String title();
    Node view();
    void refresh();
}