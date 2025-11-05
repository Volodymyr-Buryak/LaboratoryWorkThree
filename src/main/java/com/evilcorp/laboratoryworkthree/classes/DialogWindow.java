package com.evilcorp.laboratoryworkthree.classes;

import javafx.scene.paint.Color;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import static com.evilcorp.laboratoryworkthree.Controller.getNameColor;

public final class DialogWindow {
    public static void showGuide() {
        Dialog<Void> dialog = new Dialog<>();
        String title = "Guide to the Game";
        String guideText = """
                Welcome to the Game!
                
                1. Select your color and board size from the dropdown menus;
                2. Click on the board to make your move;
                3. The computer will respond with its move based on the selected difficulty level;
                4. The game continues until there are no more valid moves left.
                
                Enjoy playing!""";
        dialog.getDialogPane().setPrefSize(450, 200);
        buildDialog(dialog, title, guideText, ButtonType.CLOSE);
    }

    public static void showWinDialog(Color winner) {
        Dialog<Void> dialog = new Dialog<>();
        String title = "Victory!";
        String content = "Congratulations, you won!\nWinning color: " + getNameColor(winner);
        buildDialog(dialog, title, content, ButtonType.OK);
    }

    public static void showGameOverDialog(Color loser) {
        Dialog<Void> dialog = new Dialog<>();
        String title = "Game Over(";
        String content = "Sorry, you lost.\nOpponent’s  color: " + getNameColor(loser);
        buildDialog(dialog, title, content, ButtonType.OK);
    }

    private static void buildDialog(Dialog<Void> dialog, String title, String content, ButtonType buttonType) {
        dialog.setTitle(title);
        dialog.setContentText(content);
        dialog.getDialogPane().getButtonTypes().add(buttonType);
        dialog.showAndWait();
    }
}
