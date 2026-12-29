package moi3.datamonitor;

/** Applies the tile pointer colour to the orange artwork of the full-screen monitors. */
public final class MonitorAccent {
    /** The orange painted into the donor artwork. */
    static final int ARTWORK=0xFFF76120;
    private MonitorAccent(){}

    /** Selected pointer colour; the artwork colour when the tile module is not installed. */
    public static int color(){
        try{return (Integer)Class.forName("moi3.performance.HmiPlusSettings").getMethod("accentColor").invoke(null);}
        catch(ClassNotFoundException absent){return ARTWORK;}
        catch(ReflectiveOperationException|LinkageError failure){System.err.println("[MONITOR] Pointer colour unavailable: "+failure);return ARTWORK;}
    }

    /** Copy of RGBA pixels with the orange share of each pixel replaced; neutral pixels and alpha are kept. */
    public static byte[] tint(byte[] rgba,int argb){
        byte[] result=rgba.clone();
        int range=(ARTWORK>>16&255)-(ARTWORK&255);
        boolean orange=false;
        for(int i=0;i<rgba.length;i+=4)
            if(rgba[i+3]!=0&&(rgba[i]&255)-(rgba[i+2]&255)>range/2){orange=true;break;}
        for(int i=0;i<rgba.length;i+=4){
            int share=Math.max(0,Math.min(range,(rgba[i]&255)-(rgba[i+2]&255)));
            for(int channel=0;channel<3;channel++){
                int shift=16-8*channel,wanted=argb>>shift&255,value=rgba[i+channel]&255;
                // Artwork without orange is a white mask.
                int next=orange?value+share*(wanted-(ARTWORK>>shift&255))/range:value*wanted/255;
                result[i+channel]=(byte)Math.max(0,Math.min(255,next));
            }
        }
        return result;
    }
}
