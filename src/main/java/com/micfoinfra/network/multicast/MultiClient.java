package com.micfoinfra.network.multicast;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.micfoinfra.network.ProtocolCore;

public class MultiClient {
  private int port;

  public MultiClient(int port){
    this.port = port;
  }

  public List<byte[]> listen(long milis) throws Exception{
    List<byte[]> packages = new ArrayList<>();
    byte[] buffer = new byte[ProtocolCore.UDP_PACKAGE_SIZE];
    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
    InetAddress group = InetAddress.getByName(ProtocolCore.UDP_MULTICAST_IP);
    long end = System.currentTimeMillis() + milis;

    MulticastSocket socket = new MulticastSocket(port);
    socket.joinGroup(new InetSocketAddress(group, port), null);
    while(System.currentTimeMillis() < end){
      socket.setSoTimeout((int) Math.max(1, milis - System.currentTimeMillis()));
      try {
        packet.setLength(buffer.length);
        socket.receive(packet);
        packages.add(Arrays.copyOfRange(buffer, packet.getOffset(), packet.getOffset() + packet.getLength()));
      }
      catch (SocketTimeoutException e) {
      }
    }

    socket.close();
    return packages;
  }


}
