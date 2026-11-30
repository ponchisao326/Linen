package com.victorgponce.linen.io;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;

public final class PlayerSavingWarning implements RuntimeFeature {

    @Override
    public Feature feature() {
        return IoFeatures.DISABLE_PLAYER_SAVING;
    }

    @Override
    public void install() {
        Linen.LOGGER.warn("Linen {} is on, player data such as inventories and positions is never written to playerdata and is lost on quit or restart", IoFeatures.DISABLE_PLAYER_SAVING.id());
    }
}
