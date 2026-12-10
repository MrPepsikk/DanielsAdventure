package postavy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PostavaTest {

    private Postava vytvorPostavu(int zdravi, int maximalniZdravi) {
        return new Postava("Test", zdravi, maximalniZdravi) {};
    }

    // ISSUE 19 - Validace počátečního zdraví

    @Test
    void konstruktorOdmitneZaporneZdravi() {
        assertThrows(IllegalArgumentException.class,
                () -> vytvorPostavu(-10, 100));
    }

    @Test
    void konstruktorOdmitneZdraviNadMaximem() {
        assertThrows(IllegalArgumentException.class,
                () -> vytvorPostavu(150, 100));
    }

    @Test
    void konstruktorOdmitneZaporneMaximalniZdravi() {
        assertThrows(IllegalArgumentException.class,
                () -> vytvorPostavu(0, -100));
    }

    @Test
    void konstruktorPrijmePlatneZdravi() {
        Postava postava = vytvorPostavu(50, 100);

        assertEquals(50, postava.getZdravi());
        assertEquals(100, postava.getMaximalniZdravi());
    }

    @Test
    void konstruktorPrijmeNuloveZdravi() {
        Postava postava = vytvorPostavu(0, 100);

        assertEquals(0, postava.getZdravi());
    }

    @Test
    void konstruktorPrijmeMaximalniZdravi() {
        Postava postava = vytvorPostavu(100, 100);

        assertEquals(100, postava.getZdravi());
    }

    // ISSUE 20 - Záporné poškození

    @Test
    void uberZdraviOdmitneZapornePoskozeni() {
        Postava postava = vytvorPostavu(50, 100);

        assertThrows(IllegalArgumentException.class,
                () -> postava.uberZdravi(-20));

        assertEquals(50, postava.getZdravi());
    }

    @Test
    void uberZdraviSpravneOdectePoskozeni() {
        Postava postava = vytvorPostavu(50, 100);

        postava.uberZdravi(20);

        assertEquals(30, postava.getZdravi());
    }

    @Test
    void uberZdraviNeklesnePodNulu() {
        Postava postava = vytvorPostavu(50, 100);

        postava.uberZdravi(100);

        assertEquals(0, postava.getZdravi());
    }

    @Test
    void nulovePoskozeniNezmeniZdravi() {
        Postava postava = vytvorPostavu(50, 100);

        postava.uberZdravi(0);

        assertEquals(50, postava.getZdravi());
    }

    // ISSUE 21 - Záporné léčení

    @Test
    void priberZdraviOdmitneZaporneLeceni() {
        Postava postava = vytvorPostavu(50, 100);

        assertThrows(IllegalArgumentException.class,
                () -> postava.priberZdravi(-20));

        assertEquals(50, postava.getZdravi());
    }

    @Test
    void priberZdraviSpravnePricteLeceni() {
        Postava postava = vytvorPostavu(50, 100);

        postava.priberZdravi(20);

        assertEquals(70, postava.getZdravi());
    }

    @Test
    void priberZdraviNeprekrociMaximum() {
        Postava postava = vytvorPostavu(80, 100);

        postava.priberZdravi(50);

        assertEquals(100, postava.getZdravi());
    }

    @Test
    void nuloveLeceniNezmeniZdravi() {
        Postava postava = vytvorPostavu(50, 100);

        postava.priberZdravi(0);

        assertEquals(50, postava.getZdravi());
    }

    // ISSUE 22 - Přetečení zdraví

    @Test
    void priberZdraviZabraniPreteceni() {
        Postava postava = vytvorPostavu(50, 100);

        postava.priberZdravi(Integer.MAX_VALUE);

        assertEquals(100, postava.getZdravi());
    }

    @Test
    void priberZdraviZabraniPreteceniPriMaximalnimInt() {
        Postava postava = vytvorPostavu(
                Integer.MAX_VALUE - 10,
                Integer.MAX_VALUE
        );

        postava.priberZdravi(20);

        assertEquals(Integer.MAX_VALUE, postava.getZdravi());
    }

    @Test
    void maximalniPoskozeniNeklesnePodNulu() {
        Postava postava = vytvorPostavu(50, 100);

        postava.uberZdravi(Integer.MAX_VALUE);

        assertEquals(0, postava.getZdravi());
    }
}