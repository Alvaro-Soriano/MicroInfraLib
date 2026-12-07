package com.micfoinfra.network.packets;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import com.micfoinfra.network.ProtocolCore;

public class PacketCore {

  private final PacketType type;
  private final String ip;
  private final long unixtime;
  private final String name;
  private final byte[] content;



  public PacketCore(PacketType type, String name, String ip, byte[] content) {
    if (name.length() > ProtocolCore.MAX_NAME_LENGTH) {
      throw new IllegalArgumentException(
          "Name is longer than " + ProtocolCore.MAX_NAME_LENGTH + " characters, current length " + name.length());
    }

    if (ip.length() > ProtocolCore.MAX_IP_LENGTH) {
      throw new IllegalArgumentException(
          "ip is longer than " + ProtocolCore.MAX_IP_LENGTH + " characters, current length " + ip.length());
    }

    this.type = Objects.requireNonNull(type);
    this.ip = Objects.requireNonNull(ip);
    this.unixtime = Instant.now().getEpochSecond();
    this.name = Objects.requireNonNull(name);
    this.content = Objects.requireNonNull(content);
  }

  public PacketCore(PacketType type, String name, String ip, String content) {
    byte[] contentArr = content.getBytes(ProtocolCore.MSG_CHARSET);
    this(type, name, ip, contentArr);
  }

  protected PacketCore(PacketType type, String name, String ip, long unixtime, byte[] content) {
    this.type = type;
    this.name = name;
    this.ip = ip;
    this.unixtime = unixtime;
    this.content = content;
  }


  public byte[] getBytes() {
    ByteArrayOutputStream message = new ByteArrayOutputStream();
    message.writeBytes(ProtocolCore.MSG_START_BYTES);
    message.write(ProtocolCore.PROTOCOL_VERSION);
    message.writeBytes(this.getType().bytes());
    ProtocolCore.writeStringStream(message, getIp());
    ProtocolCore.writeLongStream(message, getUnixtime());
    ProtocolCore.writeStringStream(message, getName());
    message.writeBytes(this.getContent());

    byte[] body = message.toByteArray();
    long crc = ProtocolCore.generateCRC32(body, 0, body.length);
    message.writeBytes(ByteBuffer.allocate(ProtocolCore.CRC_BYTES).putInt((int) crc).array());

    return message.toByteArray();
  }

  public static Optional<PacketCore> parse(byte[] data, int length) {
      int payloadLength = length;

      if (payloadLength < ProtocolCore.MIN_PACKET_LENGTH) {
        return Optional.empty();
      }

      int bodyLength = payloadLength - ProtocolCore.CRC_BYTES;
      long receivedCrc = ByteBuffer.wrap(data, bodyLength, ProtocolCore.CRC_BYTES).getInt() & 0xFFFFFFFFL;
      long calculatedCrc = ProtocolCore.generateCRC32(data, 0, bodyLength);

      if (receivedCrc != calculatedCrc) {
        return Optional.empty();
       
      }

      ByteBuffer buf = ByteBuffer.wrap(data, 0, bodyLength);
      byte[] start = new byte[ProtocolCore.MSG_START_LENGTH];
      buf.get(start);

      if (!Arrays.equals(start, ProtocolCore.MSG_START_BYTES)) {
        return Optional.empty(); 
      }

      byte version = buf.get();
      if (version != ProtocolCore.PROTOCOL_VERSION) {
        return Optional.empty();
      }

      PacketType type = PacketType.parse(buf);
      String ip = ProtocolCore.readString(buf);
      long unixtime = buf.getLong();
      String name = ProtocolCore.readString(buf);
      byte[] content = new byte[buf.remaining()];
      buf.get(content);

      return Optional.of(new PacketCore(type, name, ip,unixtime, content));

  }

  public PacketType getType() {
    return type;
  }

  public String getIp() {
    return ip;
  }

  public long getUnixtime() {
    return unixtime;
  }

  public String getName() {
    return name;
  }

  public byte[] getContent() {
    return content;
  }

  @Override
  public String toString() {
    return "PacketCore [Type=" + getType() + ", Ip=" + getIp() + ", Unixtime=" + getUnixtime()
        + ", Name=" + getName() + "]";
  }

  

}
