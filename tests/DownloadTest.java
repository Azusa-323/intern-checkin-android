package cn.local.intern;
import java.io.*;
import java.net.URL;

class DownloadTest {
    static int checks;
    static void check(boolean ok){ if(!ok) throw new AssertionError(checks); checks++; }
    static final String HASH="sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
    static final Release apk=new Release("v0.9","","Intern-0.9.apk",3,HASH);
    static boolean accepted(String text)throws Exception{
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        int[] percent={0};
        try {
            ApkDownload.copy(apk,new ByteArrayInputStream(text.getBytes("UTF-8")),out,n->percent[0]=n);
            return percent[0]==100&&out.toString("UTF-8").equals(text);
        }catch(IOException e){return false;}
    }
    public static void main(String[] args)throws Exception{
        check(apk.downloadable());
        check(!new Release("v0.9","","Intern-0.9.apk",3,"").downloadable());
        check(!new Release("v0.9","","Intern-0.9.apk",0,HASH).downloadable());
        check(!new Release("v0.9","","Intern-0.9.apk",Long.MAX_VALUE,HASH).downloadable());
        check(!new Release("v0.9","","",3,HASH).downloadable());
        java.util.List<Integer> progress=new java.util.ArrayList<>();
        InputStream chunks=new ByteArrayInputStream(new byte[]{97,98,99}){
            public int read(byte[] b,int off,int len){return super.read(b,off,1);}
        };
        ApkDownload.copy(apk,chunks,new ByteArrayOutputStream(),progress::add);
        check(progress.equals(java.util.Arrays.asList(33,66,100)));
        check(accepted("abc"));
        check(!accepted("abd"));
        check(!accepted("ab"));
        check(!accepted("abcd"));
        check(ApkDownload.allowed(new URL(apk.link)));
        check(ApkDownload.allowed(new URL("https://release-assets.githubusercontent.com/file")));
        for(String url:new String[]{"http://github.com","https://github.com.example.org","https://github.com:8443","https://user@github.com","https://example.org"})
            check(!ApkDownload.allowed(new URL(url)));
        check(UpdateNetwork.sources(null).length==3);
        check(UpdateNetwork.sources(apk).length==3);
        for(String source:UpdateNetwork.sources(apk))check(ApkDownload.allowed(new URL(source)));
        for(String source:UpdateNetwork.sources(null))check(ApkDownload.allowed(new URL(source)));
        check(UpdateNetwork.http(403,"0").getMessage().contains("受限"));
        check(UpdateNetwork.http(429,null).getMessage().contains("受限"));
        check(UpdateNetwork.reason(new java.net.UnknownHostException()).contains("解析"));
        check(UpdateNetwork.reason(new java.net.SocketTimeoutException()).contains("超时"));
        Thread.currentThread().interrupt();
        try{check(!accepted("abc"));}finally{Thread.interrupted();}
        System.out.println("Download checks PASS: "+checks);
    }
}
