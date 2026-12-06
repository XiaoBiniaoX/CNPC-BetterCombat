package org.cnpccombat.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import noppes.npcs.entity.data.DataDisplay;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * DataAI 动画组的客户端镜像。CNPC spawn 只同步部分 AI 字段，
 * 因此借 DataDisplay.save/readToNBT 同步持握姿态需要的组 ID。
 * 写入仍由 DataAI 驱动；CNPC 自有存档方法不参与 SRG 映射。
 */
@Mixin(DataDisplay.class)
public abstract class DataDisplayAnimGroupMixin implements NpcAnimGroupMirror {
    @Unique
    private static final String CNPC$ANIM_GROUP_KEY = "CnpcCombatAnimGroupMirror";

    @Unique
    private static final int CNPC$MAX_LENGTH = 256;

    @Unique
    @Nullable
    private String cnpc$animGroupMirror;

    @Override
    @Nullable
    public String cnpc$getAnimGroupMirror() {
        return this.cnpc$animGroupMirror;
    }

    @Override
    public void cnpc$setAnimGroupMirror(@Nullable String groupId) {
        if (groupId == null || groupId.isBlank() || groupId.length() > CNPC$MAX_LENGTH) {
            this.cnpc$animGroupMirror = null;
            return;
        }
        this.cnpc$animGroupMirror = groupId;
    }

    @Inject(method = "readToNBT", at = @At("TAIL"), remap = false)
    private void cnpc$readAnimGroup(CompoundTag compound, CallbackInfo ci) {
        if (compound != null && compound.contains(CNPC$ANIM_GROUP_KEY, Tag.TAG_STRING)) {
            this.cnpc$setAnimGroupMirror(compound.getString(CNPC$ANIM_GROUP_KEY));
        } else {
            this.cnpc$animGroupMirror = null;
        }
    }

    @Inject(method = "save", at = @At("TAIL"), remap = false)
    private void cnpc$saveAnimGroup(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
        String group = this.cnpc$animGroupMirror;
        if (compound != null && group != null && !group.isBlank()) {
            compound.putString(CNPC$ANIM_GROUP_KEY, group);
        }
    }
}
