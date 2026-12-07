package com.micfoinfra.network.packets;

import java.nio.ByteBuffer;
import java.util.Optional;

import com.micfoinfra.network.ProtocolCore;

public enum PacketType {
    MULTICAST,
    UNICAST;

    private final byte[] bytes = name().getBytes(ProtocolCore.MSG_CHARSET);
    private static final PacketType[] VALUES = values();

    public byte[] bytes() {
      return bytes.clone();
    }

    public static Optional<PacketType> parse(String s) {
      try {
        return Optional.of(valueOf(s));
      } catch (IllegalArgumentException e) {
        return Optional.empty();
      }
    }

    public static PacketType parse(ByteBuffer buf) {
      for (PacketType t : VALUES) {
        int n = t.bytes.length;
        if (buf.remaining() >= n
            && buf.slice().limit(n).equals(ByteBuffer.wrap(t.bytes))) {
          buf.position(buf.position() + n);
          return t;
        }
      }
      return null;
    }
  }