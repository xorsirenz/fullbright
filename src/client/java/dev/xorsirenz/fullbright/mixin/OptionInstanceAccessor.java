package dev.xorsirenz.fullbright.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.OptionInstance")
public interface OptionInstanceAccessor<T> {

    @Accessor("value")
    void fullbright$setValue(T value);
}
