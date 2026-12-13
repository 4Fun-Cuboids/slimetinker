package io.github.sefiraat.slimetinker.items.workstations.modificationstation;

import io.github.sefiraat.slimetinker.items.BaseItem;

import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;

public final class DummyModificationStation {

    public static final SlimefunItemStack STACK = new BaseItem("DUMMY_MODIFICATION_STATION", MaterialCompat.safe(XMaterial.GRINDSTONE));
    public static final RecipeType TYPE = new RecipeType(Keys.sfKey(Keys.WS_DUMMY_MOD_STATION), STACK).markObtainedInWorld();

    private DummyModificationStation() {
        throw new IllegalStateException("Utility class");
    }

}

