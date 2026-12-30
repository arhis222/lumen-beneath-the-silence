package fr.gl2.lumen.model;

/** Puzzle and collectible progress beyond the original ruins. */
public final class Journey {
    private int melodyStep, lanterns, mirrorA, mirrorB, mirrorC;
    private boolean melodySolved;
    boolean gearFound, lensFound, cookieFound, cookie, journal, restored;
    public int melodyStep() { return melodyStep; }
    public int lanterns() { return lanterns; }
    public int mirrorA() { return mirrorA; }
    public int mirrorB() { return mirrorB; }
    public int mirrorC() { return mirrorC; }
    public boolean melodySolved() { return melodySolved; }
    public boolean restored() { return restored; }
    public boolean journal() { return journal; }
    public boolean cookie() { return cookie; }
    public boolean lanternsSolved() { return lanterns == 5; }
    public boolean mirrorsSolved() { return mirrorA == 2 && mirrorB == 1 && mirrorC == 3; }
    enum Note { WRONG, ADVANCED, SOLVED, COMPLETE }

    Note playNote(int note) {
        if (melodySolved) return Note.COMPLETE;
        if (note != melodyStep) {
            melodyStep = note == 0 ? 1 : 0;
            return Note.WRONG;
        }
        melodySolved = ++melodyStep == 3;
        return melodySolved ? Note.SOLVED : Note.ADVANCED;
    }

    void toggleLantern(World.Kind lamp) {
        lanterns ^= lampBit(lamp);
    }

    public boolean lit(World.Kind lamp) {
        return (lanterns & lampBit(lamp)) != 0;
    }

    private static int lampBit(World.Kind lamp) {
        return switch (lamp) {
            case LAMP_TOP -> 1;
            case LAMP_MIDDLE -> 2;
            case LAMP_BOTTOM -> 4;
            default -> throw new IllegalArgumentException("Expected a lantern");
        };
    }

    void rotateMirror(World.Kind mirror) {
        switch (mirror) {
            case MIRROR_A -> mirrorA = (mirrorA + 1) % 4;
            case MIRROR_B -> mirrorB = (mirrorB + 1) % 4;
            case MIRROR_C -> mirrorC = (mirrorC + 1) % 4;
            default -> throw new IllegalArgumentException("Expected a mirror");
        }
    }

    public String encode() {
        return melodyStep+","+lanterns+","+mirrorA+","+mirrorB+","+mirrorC+","+melodySolved+","+gearFound+","+lensFound+","+cookieFound+","+cookie+","+journal+","+restored;
    }
    public static Journey decode(String encoded) {
        Journey j=new Journey();
        if(encoded==null||encoded.isEmpty())return j;
        String[] a=encoded.split(",",-1);
        if(a.length!=12)throw new IllegalArgumentException("Invalid journey data");
        j.melodyStep=Integer.parseInt(a[0]);j.lanterns=Integer.parseInt(a[1]);
        j.mirrorA=Integer.parseInt(a[2]);j.mirrorB=Integer.parseInt(a[3]);j.mirrorC=Integer.parseInt(a[4]);
        boolean[] flags=new boolean[7];
        for(int i=0;i<7;i++) { if(!a[i+5].equals("true")&&!a[i+5].equals("false"))throw new IllegalArgumentException("Invalid journey flag");flags[i]=Boolean.parseBoolean(a[i+5]); }
        j.melodySolved=flags[0];j.gearFound=flags[1];j.lensFound=flags[2];j.cookieFound=flags[3];j.cookie=flags[4];j.journal=flags[5];j.restored=flags[6];
        if(j.melodySolved != (j.melodyStep == 3) || j.melodyStep<0||j.melodyStep>3||j.lanterns<0||j.lanterns>7||j.mirrorA<0||j.mirrorA>3||j.mirrorB<0||j.mirrorB>3||j.mirrorC<0||j.mirrorC>3||j.cookie&&!j.cookieFound||j.restored&&(!j.gearFound||!j.lensFound))throw new IllegalArgumentException("Invalid journey progress");
        return j;
    }
}
