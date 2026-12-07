package com.micfoinfra;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.micfoinfra.network.ProtocolCore;
import com.micfoinfra.network.multicast.MultiClient;
import com.micfoinfra.network.packets.*;

public class Main {



  public static void sendMessage() throws Exception{
     InetAddress group = InetAddress.getByName("239.255.0.1");
       int port = 5000;

       try(MulticastSocket socket = new MulticastSocket()){
            PacketCore PC = new PacketCore(PacketType.MULTICAST, "TEST1", "192.168.1.1", "test1234");
            byte[] data = PC.getBytes();
            socket.send(new DatagramPacket(data,data.length, group,port));
            System.out.println("test");
       }
  }


  public static void main(String[] args) throws Exception {
    PacketCore PC = new PacketCore(PacketType.MULTICAST, "TEST1", "192.168.1.1", "test1234");
    MultiClient client = new MultiClient(5000);

    byte[] data = PC.getBytes();
    Optional<PacketCore> mp = PacketCore.parse(data, data.length);
    System.out.println(mp);


    Thread hilo1 = new Thread(() -> {
        try {
          List<byte[]> lista = client.listen(10000);
          
          for(byte[] d : lista ){
              Optional<PacketCore> mp2 = PacketCore.parse(d, d.length);
              if(mp2.isEmpty()) continue;
              System.out.println(mp2.get());
          }

          System.out.println(lista.size());
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
    });
    Thread hilo2 = new Thread(() -> {
        for(int i=0; i<= 5; i++){
          
          try {
            sendMessage();
            Thread.sleep(1000);
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
        }
    });
    hilo1.start();
    hilo2.start();
    hilo1.join();
    hilo2.join();
    System.out.println("Fin");
    



  }
}

/* MPacket mp = new MPacket("1", Mtypes.ADDR_CHANGE);
    byte[] sendBytes = mp.getBytes();

    System.out.println(mp);

    Optional<MPacket> result = MPacket.fromBytes(sendBytes,sendBytes.length);
    if (result.isPresent()) {
      MPacket mp2 = result.get();
      System.out.println(mp2);

    } */