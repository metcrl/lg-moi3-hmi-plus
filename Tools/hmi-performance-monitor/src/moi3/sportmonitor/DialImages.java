package moi3.sportmonitor;

import de.vw.mib.graphics.Insets;
import de.vw.mib.graphics.image.Image;
import de.vw.mib.graphics.image.ScaleImage;
import de.vw.mib.graphics.image.spi.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.ByteBuffer;
import java.util.*;

/** Own namespace only; all factory images and other modules remain delegated. */
final class DialImages implements InvocationHandler {
    private static final int BASE=0x6f000000;
    private static final int[] IDS={1722,1723,1724,1725,1726,1727,1728,1729,1730,1731,1732,1733,1734,2009,2139};
    private static DialImages installed;
    /** Colours in use; position + 1 is stored in bits 12-23 of a tinted image ID. */
    private static final java.util.List<Integer> accents=new java.util.concurrent.CopyOnWriteArrayList<Integer>();
    private final ImageSPI delegate;
    private final Map<Integer,byte[]> pixels=new HashMap<Integer,byte[]>();
    private final Map<Integer,int[]> dimensions=new HashMap<Integer,int[]>();
    private final Set<ByteBuffer> owned=Collections.newSetFromMap(new IdentityHashMap<ByteBuffer,Boolean>());
    private DialImages(ImageSPI delegate)throws IOException {
        this.delegate=delegate;
        for(int id:IDS)try(InputStream stream=DialImages.class.getResourceAsStream("assets/"+id+".png")){
            if(stream==null)throw new IOException("Missing donor dial artwork: "+id);
            PngRgba image=PngRgba.read(stream);pixels.put(BASE+id,image.pixels);dimensions.put(BASE+id,new int[]{image.width,image.height});
        }
    }
    static synchronized void install()throws IOException {
        if(installed!=null)return;
        ImageSPI service=de.vw.mib.graphics.image.internal.ServiceManager.imageSPI;
        if(service==null)throw new IOException("Image service is not ready");
        DialImages provider=new DialImages(service);
        de.vw.mib.graphics.image.internal.ServiceManager.imageSPI=(ImageSPI)Proxy.newProxyInstance(
            ImageSPI.class.getClassLoader(),new Class<?>[]{ImageSPI.class},provider);
        installed=provider;
    }
    static Image image(int donorId){return new Image(new ScaleImage(BASE+donorId,new Insets(),ScaleImage.SCALEMODE_INTERPOLATE));}
    /** The same artwork with its orange parts in the given colour. */
    static synchronized Image image(int donorId,int argb){
        int slot=accents.indexOf(argb)+1;
        if(slot==0){
            // shortcut: 4095 colours per HMI start, then the original artwork; reuse slots if that is ever reached.
            if(accents.size()==4095)return image(donorId);
            accents.add(argb);slot=accents.size();
        }
        return image(slot<<12|donorId);
    }
    public Object invoke(Object proxy,Method method,Object[] args)throws Throwable {
        if(method.getName().equals("loadImageFromSkin")&&args!=null&&args.length==2&&args[1] instanceof Integer){
            int id=(Integer)args[1],slot=(id&0xff000000)==BASE?id>>12&0xfff:0;
            if(slot>accents.size())slot=0;
            if(slot>0)id=BASE|id&0xfff;
            byte[] data=pixels.get(id);
            if(data!=null){
                if(slot>0)data=moi3.datamonitor.MonitorAccent.tint(data,accents.get(slot-1));
                int[] size=dimensions.get(id);ByteBuffer buffer=ByteBuffer.allocateDirect(data.length);buffer.put(data);buffer.flip();
                synchronized(owned){owned.add(buffer);}
                return new NativeImage(buffer,size[0],size[1],NativeImage.FORMAT_RGBA8,false);
            }
        }
        if(method.getName().equals("releaseImage")&&args!=null&&args.length==1)
            synchronized(owned){if(owned.remove(args[0]))return null;}
        try{return method.invoke(delegate,args);}catch(InvocationTargetException error){throw error.getCause();}
    }
}
