package com.dctimer.glow;

import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Portable style snapshots. This codec has no Android dependency and never accepts a path or URI from the manifest. */
public final class GlowPresetZip {
    static final String MANIFEST = "glow.properties", IMAGE = "background.image", VIDEO = "background.video", ICON = "icon.png";
    static final int MIB = 1024 * 1024, MAX_ZIP = 300 * MIB;
    private static final String HEADER = "format=DCTimerGlow\nversion=1\n";
    private static final Set<String> FLAGS = keys("monoscr showscr showstat wcainsp glow_snd_inspect glow_snd_start glow_snd_stop");
    private static final Set<String> COLORS = keys("cl0 cl1 cl2 cl3 cl4 cl5 cl6 glow_timer_color glow_formula_color");
    private static final Set<String> FRAMING = keys("bg_x bg_y bg_zoom");
    private static final Map<String,int[]> RANGES = new LinkedHashMap<>();
    static final Set<String> STYLE;
    static {
        range("glow_preset",0,46); range("tfont",0,7); range("glow_formula_font",-1,7);
        range("ttsize",30,160); range("stsize",12,72); range("navpos",0,1);
        range("glow_timer_alpha glow_formula_alpha glow_snd_volume",0,100);
        range("opac",20,100); range("svsize",160,320);
        Set<String> fields = new LinkedHashSet<>(RANGES.keySet());
        fields.addAll(FLAGS); fields.addAll(COLORS);
        STYLE = Collections.unmodifiableSet(fields);
    }

    private static Set<String> keys(String list) { return new LinkedHashSet<>(Arrays.asList(list.split(" "))); }
    private static void range(String names, int lo, int hi) {
        for (String name : keys(names)) RANGES.put(name,new int[]{lo,hi});
    }
    public static final class TooLarge extends IOException { }
    public static final class Unsupported extends IOException { }
    static void check(boolean valid) throws IOException { if (!valid) throw new IOException("Invalid Glow preset"); }

    // Absent style fields mean 'follow the theme', and must not be materialized as explicit overrides.
    public static final class Profile {
        public final Map<String,Object> values;
        public final int media;
        public final boolean hidden;
        public final String icon;
        Profile(Map<String,Object> v, int m, boolean h, String i) throws IOException {
            check(v.containsKey("glow_preset") && m>=0 && m<=2 && (m!=0 || h));
            check("keep".equals(i) || "default".equals(i) || "include".equals(i));
            values=Collections.unmodifiableMap(v); media=m; hidden=h; icon=i;
        }
        public int number(String key, int fallback) {
            Object x=values.get(key); return x instanceof Integer ? (Integer)x : fallback;
        }
        public boolean flag(String key, boolean fallback) {
            Object x=values.get(key); return x instanceof Boolean ? (Boolean)x : fallback;
        }
        String attachment() { return media==1 ? IMAGE : media==2 ? VIDEO : null; }
    }

    private static boolean bool(String s) throws IOException {
        check("true".equals(s) || "false".equals(s)); return "true".equals(s);
    }
    private static int integer(String s) throws IOException {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { throw new IOException("Bad number",e); }
    }
    private static Object parse(String k, String text, int media) throws IOException {
        if (FLAGS.contains(k)) return bool(text);
        if (COLORS.contains(k)) return integer(text);
        if (FRAMING.contains(k)) {
            check(media==1);
            float f;
            try { f=Float.parseFloat(text); } catch (NumberFormatException e) { throw new IOException("Bad crop",e); }
            check(k.equals("bg_zoom") ? f>=1 && f<=5 : f>=0 && f<=1);
            return f;
        }
        int[] bounds=RANGES.get(k);
        check(bounds!=null);
        int n=integer(text); check(n>=bounds[0] && n<=bounds[1]);
        return n;
    }

    public static Profile snapshot(Map<String,?> saved,int preset,int media,boolean hidden,String icon) throws IOException {
        Map<String,Object> out=new LinkedHashMap<>();
        for (String k:STYLE) if (saved.containsKey(k)) out.put(k,parse(k,String.valueOf(saved.get(k)),media));
        out.put("glow_preset",parse("glow_preset",String.valueOf(preset),media));
        if (media==1) for (String k:FRAMING) if (saved.containsKey(k)) out.put(k,parse(k,String.valueOf(saved.get(k)),media));
        return new Profile(out,media,media==0 || hidden,icon);
    }

    private static byte[] encode(Profile p) throws IOException {
        StringBuilder s=new StringBuilder(HEADER).append("media=").append(p.media)
                .append("\nhidden=").append(p.hidden).append("\nicon=").append(p.icon).append('\n');
        for (Map.Entry<String,Object> field:p.values.entrySet()) s.append(field.getKey()).append('=').append(field.getValue()).append('\n');
        return s.toString().getBytes("UTF-8");
    }
    private static Profile decode(byte[] raw) throws IOException {
        Map<String,String> fields=new LinkedHashMap<>();
        for (String line:new String(raw,"UTF-8").split("\\r?\\n")) {
            if (line.isEmpty()) continue;
            int at=line.indexOf('='); check(at>0 && line.length()<100);
            check(fields.put(line.substring(0,at),line.substring(at+1))==null);
        }
        check("DCTimerGlow".equals(fields.remove("format")));
        if (!"1".equals(fields.remove("version"))) throw new Unsupported();
        int media=integer(fields.remove("media"));
        boolean hidden=bool(fields.remove("hidden"));
        String icon=fields.remove("icon");
        Map<String,Object> values=new LinkedHashMap<>();
        for (Map.Entry<String,String> pair:fields.entrySet()) values.put(pair.getKey(),parse(pair.getKey(),pair.getValue(),media));
        return new Profile(values,media,hidden,icon);
    }

    private static int limit(String name) throws IOException {
        if (MANIFEST.equals(name)) return 16384;
        if (ICON.equals(name)) return 4*MIB;
        if (IMAGE.equals(name)) return 32*MIB;
        if (VIDEO.equals(name)) return 256*MIB;
        throw new IOException("Unexpected ZIP entry");
    }
    static long copy(InputStream in, OutputStream out,int max,CRC32 crc) throws IOException {
        check(in!=null && out!=null);
        byte[] buffer=new byte[65536]; int count; long total=0;
        while ((count=in.read(buffer))!=-1) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            if ((total+=count)>max) throw new TooLarge();
            if (crc!=null) crc.update(buffer,0,count);
            out.write(buffer,0,count);
        }
        check(total>0); return total;
    }
    private static void add(ZipOutputStream z,String entry,InputStream data) throws IOException {
        z.putNextEntry(new ZipEntry(entry)); copy(data,z,limit(entry),null); z.closeEntry();
    }
    /** Closes the destination. The caller owns input streams. */
    public static void write(OutputStream destination,Profile p,InputStream media,InputStream icon) throws IOException {
        try (ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(destination))) {
            check((media!=null)==(p.media!=0) && (icon!=null)==p.icon.equals("include"));
            z.setLevel(Deflater.BEST_SPEED);
            add(z,MANIFEST,new ByteArrayInputStream(encode(p)));
            if (media!=null) add(z,p.attachment(),media);
            if (icon!=null) add(z,ICON,icon);
        }
    }
    private static void read(ZipFile z,String name,OutputStream out) throws IOException {
        ZipEntry e=z.getEntry(name); check(e!=null);
        CRC32 crc=new CRC32();
        try (InputStream in=z.getInputStream(e)) {
            long n=copy(in,out,limit(name),crc);
            check(n==e.getSize() && crc.getValue()==e.getCrc());
        }
    }
    /** Caller provides a fresh private directory; no archive-supplied path is ever resolved. */
    public static Profile unpack(File archive,File staging) throws IOException {
        if (archive.length()>MAX_ZIP) throw new TooLarge();
        check(staging.isDirectory());
        try (ZipFile z=new ZipFile(archive)) {
            check(z.size()>=1 && z.size()<=3);
            Enumeration<? extends ZipEntry> entries=z.entries();
            Set<String> names=new HashSet<>();
            while (entries.hasMoreElements()) {
                ZipEntry e=entries.nextElement();
                check(names.add(e.getName()) && !e.isDirectory() && e.getSize()>0);
                if (e.getSize()>limit(e.getName())) throw new TooLarge();
            }
            ByteArrayOutputStream text=new ByteArrayOutputStream();
            read(z,MANIFEST,text);
            Profile p=decode(text.toByteArray());
            names.remove(MANIFEST);
            Set<String> expected=new LinkedHashSet<>();
            if (p.media!=0) expected.add(p.attachment());
            if (p.icon.equals("include")) expected.add(ICON);
            check(names.equals(expected));
            for (String name:expected) {
                File target=new File(staging,name); check(target.createNewFile());
                try (OutputStream out=new FileOutputStream(target)) { read(z,name,out); }
            }
            return p;
        }
    }
}
