package org.dreeam.leaf.event;

import java.net.SocketAddress;
import java.util.UUID;

public class AsyncPreAuthenticateEvent extends studio.heavyblock.forky.event.AsyncPreAuthenticateEvent {
    public AsyncPreAuthenticateEvent(final String username, final UUID uuid, final SocketAddress address) {
        super(username, uuid, address);
    }
    public AsyncPreAuthenticateEvent(final String username, final UUID uuid, final SocketAddress address, final boolean cancelled) {
        super(username, uuid, address, cancelled);
    }
}
