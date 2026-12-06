package org.cnpccombat.mixin.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import noppes.npcs.client.gui.model.GuiCreationEntities;
import noppes.npcs.client.gui.model.GuiCreationScreenInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.cnpccombat.api.NpcAnimationSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 模型页的独立 BC 动画开关，沿原 DISPLAY 保存链路同步。
 * 不覆写 drawNpc，保留 Gecko 等扩展的框内预览。
 * init 是 Screen override，需在 build.gradle 补 CNPC 的 SRG refmap。
 */
@Mixin(value = GuiCreationEntities.class, priority = 1001)
@OnlyIn(Dist.CLIENT)
public abstract class GuiCreationEntitiesAnimationMixin extends GuiCreationScreenInterface {
    private GuiCreationEntitiesAnimationMixin() {
        super(null);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void cnpc$addAnimationToggle(CallbackInfo ci) {
        NpcAnimationSettings data = (NpcAnimationSettings) this.npc.display;
        this.addButton(new GuiButtonNop(this, 733, this.guiLeft + 126, this.guiTop + 210,
                74, 20, data.cnpc$isBcAnimationEnabled()
                ? "cnpccombat.gui.bcAnimationOn" : "cnpccombat.gui.bcAnimationOff", b -> {
            data.cnpc$setBcAnimationEnabled(!data.cnpc$isBcAnimationEnabled());
            ((GuiButtonNop) b).setDisplayText(data.cnpc$isBcAnimationEnabled()
                    ? "cnpccombat.gui.bcAnimationOn" : "cnpccombat.gui.bcAnimationOff");
        }));
    }
}
