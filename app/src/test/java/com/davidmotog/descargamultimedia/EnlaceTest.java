package com.davidmotog.descargamultimedia;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
public class EnlaceTest {
    @Test public void radio() {
        String url="https://www.youtube.com/watch?v=veNTPqaokdo&list=RDMMveNTPqaokdo&start_radio=1";
        assertEquals(url, Enlace.extraer(url));
    }
    @Test public void compartir() {
        assertEquals("https://youtu.be/abcd", Enlace.extraer("Mi canción\nhttps://youtu.be/abcd texto"));
    }
    @Test public void invalido() {
        for (String s: new String[]{null,"","file:///tmp/test","--exec","http://","https://user:pass@example.org/"})
            assertEquals("",Enlace.extraer(s));
    }
}
