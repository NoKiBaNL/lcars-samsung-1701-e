package io.github.nokibanl.amberconsole;

import android.app.PendingIntent;
import android.content.Intent;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** The buttons for the quick panel. Android only allows its own panel to connect to them. */
final class Tiles {
    private Tiles() {}

    /** Switches Red Alert on and off. */
    public static class Alert extends TileService {
        @Override
        public void onStartListening() {
            show();
        }

        @Override
        public void onClick() {
            Look.setAlert(this, !Look.alert(this));
            show();
        }

        private void show() {
            Tile tile = getQsTile();
            if (tile == null) return;
            tile.setState(Look.alert(this) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    /** Goes to the next set of colours. */
    public static class Colours extends TileService {
        @Override
        public void onStartListening() {
            show();
        }

        @Override
        public void onClick() {
            // During Red Alert the first tap only brings the normal colours back
            Look.choose(this, Look.alert(this) ? Look.scheme(this) : (Look.scheme(this) + 1) % Palette.CHOICES);
            show();
        }

        private void show() {
            Tile tile = getQsTile();
            if (tile == null) return;
            tile.setState(Tile.STATE_ACTIVE);
            tile.setSubtitle(getString(Look.NAMES[Look.current(this)]));
            tile.updateTile();
        }
    }

    /** Opens the calculator. On a locked phone Android asks to unlock first. */
    public static class Calculator extends TileService {
        @Override
        public void onStartListening() {
            Tile tile = getQsTile();
            if (tile == null) return;
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
        }

        @Override
        public void onClick() {
            startActivityAndCollapse(PendingIntent.getActivity(this, 20, new Intent(this, CalculatorActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
    }
}
