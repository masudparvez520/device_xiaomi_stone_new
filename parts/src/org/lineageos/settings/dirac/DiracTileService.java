package org.lineageos.settings.dirac;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class DiracTileService extends TileService {

    private DiracUtils mDiracUtils;

    @Override
    public void onStartListening() {
        super.onStartListening();
        try {
            mDiracUtils = DiracUtils.getInstance(getApplicationContext());
        } catch (Exception e) {
            mDiracUtils = null;
        }

        Tile tile = getQsTile();
        if (tile == null) return;
        if (mDiracUtils == null) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else if (mDiracUtils.isDiracEnabled()) {
            tile.setState(Tile.STATE_ACTIVE);
        } else {
            tile.setState(Tile.STATE_INACTIVE);
        }

        tile.updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        Tile tile = getQsTile();
        if (tile == null || mDiracUtils == null) return;
        if (mDiracUtils.isDiracEnabled()) {
            mDiracUtils.setEnabled(false);
            tile.setState(Tile.STATE_INACTIVE);
        } else {
            mDiracUtils.setEnabled(true);
            tile.setState(Tile.STATE_ACTIVE);
        }
        tile.updateTile();
    }
}