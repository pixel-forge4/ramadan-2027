package com.pixelforge.ramadan;

// One city: names, country, coordinates and its IANA timezone.
public class City {
    public final String ar, en, cc, tz, alias;
    public final double lat, lng;

    public City(String ar, String en, String cc, double lat, double lng, String tz, String alias) {
        this.ar = ar; this.en = en; this.cc = cc;
        this.lat = lat; this.lng = lng; this.tz = tz;
        this.alias = alias == null ? "" : alias.toLowerCase();
    }

    public String name(boolean arabic) { return arabic ? ar : en; }
}
