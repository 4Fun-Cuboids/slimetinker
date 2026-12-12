package io.github.sefiraat.slimetinker.items.workstations.smeltery;

import io.github.sefiraat.slimetinker.utils.Keys;
import io.github.sefiraat.slimetinker.utils.ThemeUtils;
import io.github.sefiraat.slimetinker.utils.enums.ThemeItemType;
import io.github.thebusybiscuit.slimefun5.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun5.api.recipes.RecipeType;
import io.github.sefiraat.slimetinker.utils.MaterialCompat;
import io.github.thebusybiscuit.slimefun5.libraries.xseries.XMaterial;

public final class DummySmelteryTrait {

    public static final SlimefunItemStack STACK = ThemeUtils.themedItemStack(
        "DUMMY_TINKERS_SMELTERY_PROP",
        MaterialCompat.safe(XMaterial.CHISELED_POLISHED_BLACKSTONE),
        ThemeItemType.MACHINE,
        "Tinker's Smeltery",
        "When a matching part is made using this",
        "metal, it will give the finished tool",
        "this property."
    );
    public static final RecipeType TYPE = new RecipeType(Keys.sfKey(Keys.WS_DUMMY_SMELTERY_TRAIT), STACK);

    private DummySmelteryTrait() {
        throw new IllegalStateException("Utility class");
    }
}

