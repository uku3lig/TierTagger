package net.uku3lig.tiertagger.mixin;

import net.minecraft.client.Minecraft;
import net.uku3lig.tiertagger.TierCache;
import net.uku3lig.tiertagger.lua.LuaApi;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    // We inject after the thread field is set so `BlockableEventLoop#getRunningThread` will work
    @Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gameThread:Ljava/lang/Thread;", shift = At.Shift.AFTER, ordinal = 0, opcode = Opcodes.PUTFIELD), method = "run")
    private void onStart(CallbackInfo ci) {
        LuaApi.loadScript();
        TierCache.init();
    }
}
