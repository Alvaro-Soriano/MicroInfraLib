package com.micfoinfra.network;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;


public final class ProtocolCore {
  //message parts sizes
  public static final int MAX_NAME_LENGTH = 100;
  public static final int MAX_IP_LENGTH = 100;
  
  //Message header and globals
  public static final Charset MSG_CHARSET = StandardCharsets.UTF_8;
  public static final String APP_NAME = "MICRO_INFRA";
  public static final String MSG_START = "=====BEGIN " + APP_NAME + "=====";
  public static final byte[] MSG_START_BYTES = MSG_START.getBytes(MSG_CHARSET);
  public static final int MSG_START_LENGTH = MSG_START_BYTES.length;
  public static final byte PROTOCOL_VERSION = 1;

  public static final int VERSION_BYTES = 1;
  public static final int CRC_BYTES = Integer.BYTES;
  public static final int MIN_PACKET_LENGTH = MSG_START_LENGTH + VERSION_BYTES + CRC_BYTES;


  //Multicast specific
  public static final int UDP_PACKAGE_SIZE = 65507;
  public static final String UDP_MULTICAST_IP = "239.255.0.1";

  



  public static void writeStringStream(ByteArrayOutputStream stream, String message){
    byte[] msgBytes = message.getBytes(MSG_CHARSET);
    stream.write(msgBytes.length);
    stream.writeBytes(msgBytes);
  }

  public static void writeLongStream(ByteArrayOutputStream stream, long value) {
    stream.writeBytes(ByteBuffer.allocate(Long.BYTES).putLong(value).array());
  }

  public static long generateCRC32(byte[] data, int offset, int length) {
    CRC32 crc = new CRC32();
    crc.update(data, offset, length);
    return crc.getValue();
  }


  public static String readString(ByteBuffer buf) {
    int len = buf.get() & 0xFF;
    byte[] bytes = new byte[len];
    buf.get(bytes);
    return new String(bytes, MSG_CHARSET);
  }
}
