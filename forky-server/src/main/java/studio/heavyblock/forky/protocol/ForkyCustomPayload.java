package studio.heavyblock.forky.protocol;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface ForkyCustomPayload extends CustomPacketPayload {

    @Override
    Type<? extends ForkyCustomPayload> type();
}
