package tn.rnu.isi.todoapp;

public class Skills {
    private int str, intel, dex, cha;

    public Skills(int cha, int dex, int intel, int str) {
        this.cha = cha;
        this.dex = dex;
        this.intel = intel;
        this.str = str;
    }
    public Skills(){
        this.cha = 0;
        this.dex = 0;
        this.intel = 0;
        this.str = 0;
    }

    public int getStr() {
        return str;
    }

    public void setStr(int str) {
        this.str = str;
    }

    public int getIntel() {
        return intel;
    }

    public void setIntel(int intel) {
        this.intel = intel;
    }

    public int getDex() {
        return dex;
    }

    public void setDex(int dex) {
        this.dex = dex;
    }

    public int getCha() {
        return cha;
    }

    public void setCha(int cha) {
        this.cha = cha;
    }
}
