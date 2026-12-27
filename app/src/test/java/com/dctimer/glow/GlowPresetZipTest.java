package com.dctimer.glow;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static com.dctimer.glow.GlowPresetZip.*;
import static org.junit.Assert.*;

public class GlowPresetZipTest {
    @Rule public TemporaryFolder tmp=new TemporaryFolder();
    private static final String BASE="format=DCTimerGlow\nversion=1\nmedia=0\nhidden=true\nicon=keep\nglow_preset=4\n";
    private File pack(String text,String extra) throws IOException {
        File f=tmp.newFile();
        try (ZipOutputStream out=new ZipOutputStream(new FileOutputStream(f))) {
            out.putNextEntry(new ZipEntry(MANIFEST));out.write(text.getBytes("UTF-8"));out.closeEntry();
            if (extra!=null) { out.putNextEntry(new ZipEntry(extra));out.write(7);out.closeEntry(); }
        }
        return f;
    }
    private void invalid(File f) throws Exception {
        File dir=tmp.newFolder();
        try { unpack(f,dir);fail("Unexpectedly accepted invalid preset"); } catch (IOException expected) { }
    }
    @Test public void styleOnlyPreservesAutomaticFontsAndExcludesPrivateState() throws Exception {
        Map<String,Object> prefs=new HashMap<>();
        prefs.put("picuri","content://local/personal");prefs.put("glow_video_uri","file:///private");
        prefs.put("session",8);prefs.put("sesname0","Secret");prefs.put("bg_x",.45f);
        prefs.put("glow_snd_volume",0);prefs.put("glow_snd_start",false);prefs.put("glow_timer_alpha",0);
        File f=tmp.newFile();write(new FileOutputStream(f),snapshot(prefs,5,0,false,"keep"),null,null);
        Profile p=unpack(f,tmp.newFolder());
        assertEquals(4,p.values.size());assertEquals(5,p.number("glow_preset",-1));assertTrue(p.hidden);
        assertFalse(p.flag("glow_snd_start",true));assertEquals(0,p.number("glow_snd_volume",-1));
        assertEquals(0,p.number("glow_timer_alpha",-1));assertFalse(p.values.containsKey("tfont"));
        try(ZipFile z=new ZipFile(f)) { assertEquals(1,z.size()); }
    }
    @Test public void cropIconAndTypedSettingsRoundTrip() throws Exception {
        byte[] media=new byte[130099], icon={1,2,3,4,5};new Random(21).nextBytes(media);
        Map<String,Object> prefs=new HashMap<>();
        prefs.put("bg_x",.25f);prefs.put("bg_y",.87f);prefs.put("bg_zoom",3.5f);
        prefs.put("ttsize",160);prefs.put("stsize",12);prefs.put("glow_formula_font",-1);
        prefs.put("glow_formula_color",0xff2244aa);prefs.put("cl5",Integer.MIN_VALUE);
        prefs.put("glow_snd_inspect",false);prefs.put("navpos",1);prefs.put("monoscr",true);
        File f=tmp.newFile(), dir=tmp.newFolder();
        write(new FileOutputStream(f),snapshot(prefs,0,1,false,"include"),new ByteArrayInputStream(media),new ByteArrayInputStream(icon));
        Profile p=unpack(f,dir);prefs.put("glow_preset",0);assertEquals(prefs,p.values);assertFalse(p.hidden);
        assertArrayEquals(media,Files.readAllBytes(new File(dir,IMAGE).toPath()));
        assertArrayEquals(icon,Files.readAllBytes(new File(dir,ICON).toPath()));
    }
    @Test public void hiddenVideoSurvivesWithoutStaleImageFraming() throws Exception {
        byte[] media={4,7,5,6};File f=tmp.newFile(),dir=tmp.newFolder();
        write(new FileOutputStream(f),snapshot(Collections.singletonMap("bg_zoom",3f),6,2,true,"default"),new ByteArrayInputStream(media),null);
        Profile p=unpack(f,dir);assertTrue(p.hidden);assertEquals(2,p.media);assertEquals("default",p.icon);
        assertFalse(p.values.containsKey("bg_zoom"));assertArrayEquals(media,Files.readAllBytes(new File(dir,VIDEO).toPath()));
    }
    @Test public void malformedFieldsAndWrongVersionAreRejected() throws Exception {
        for (String bad:new String[]{"bg_x=NaN","glow_preset=47","glow_snd_start=yes","ttsize=161","stsize=0","session=3","picuri=file:///bad","glow_snd_volume=101","tfont=8"}) invalid(pack(BASE+bad,null));
        invalid(pack(BASE.replace("media=0","media=1")+"bg_zoom=Infinity",IMAGE));
        try {unpack(pack(BASE.replace("version=1","version=2"),null),tmp.newFolder());fail();}catch(Unsupported expected) { }
    }
    @Test public void undeclaredMissingOrMisplacedAttachmentsFail() throws Exception {
        invalid(pack(BASE,ICON));invalid(pack(BASE.replace("icon=keep","icon=include"),null));
        invalid(pack(BASE.replace("media=0","media=2"),IMAGE));invalid(pack(BASE,"../x"));
        invalid(pack(BASE,"unexpected.txt"));invalid(pack(BASE.replace("format=DCTimerGlow","format=Other"),null));
    }
    @Test public void partialZipDoesNotPassAndStreamBudgetIsEnforced() throws Exception {
        File f=pack(BASE,null);
        try (RandomAccessFile a=new RandomAccessFile(f,"rw")) {a.setLength(a.length()-16);}
        invalid(f);
        try {copy(new ByteArrayInputStream(new byte[65538]),new ByteArrayOutputStream(),65536,null);fail();}catch(TooLarge expected) { }
    }
}
