package com.paytend.verification.core.validation;

import org.lionsoul.ip2region.xdb.Searcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Offline IP geolocation using ip2region.
 * Local replacement for com.paytend.base.utils.ip.RegionUtils + AddressUtils.
 */
public final class IpRegionUtils {

    private static final Logger log = LoggerFactory.getLogger(IpRegionUtils.class);
    private static final Searcher SEARCHER;
    private static final String UNKNOWN = "XX XX";

    static {
        Searcher searcher = null;
        try {
            String fileName = "ip2region.xdb";
            InputStream is = IpRegionUtils.class.getClassLoader().getResourceAsStream(fileName);
            if (is == null) {
                log.warn("ip2region.xdb not found on classpath — IP lookup disabled");
            } else {
                Path tmp = Files.createTempFile("ip2region", ".xdb");
                try (OutputStream os = Files.newOutputStream(tmp)) {
                    is.transferTo(os);
                }
                byte[] buf = Searcher.loadContentFromFile(tmp.toString());
                searcher = Searcher.newWithBuffer(buf);
                Files.deleteIfExists(tmp);
            }
        } catch (Exception e) {
            log.error("Failed to initialise ip2region searcher", e);
        }
        SEARCHER = searcher;
    }

    private IpRegionUtils() {}

    /** Returns city-level region text, e.g. "中国|0|上海|上海市|电信". */
    public static String getCityInfo(String ip) {
        if (SEARCHER == null) return UNKNOWN;
        try {
            String region = SEARCHER.search(ip.trim());
            return region.replace("0|", "").replace("|0", "");
        } catch (Exception e) {
            log.error("IP lookup failed for {}", ip);
            return UNKNOWN;
        }
    }

    /** Returns human-readable address for an IP, or "内网IP" for private ranges. */
    public static String getRealAddressByIP(String ip) {
        if (ip == null || ip.isBlank()) return UNKNOWN;
        ip = ip.contains("0:0:0:0:0:0:0:1") ? "127.0.0.1" : ip.trim();
        if (isInternalIp(ip)) return "内网IP";
        return getCityInfo(ip);
    }

    private static boolean isInternalIp(String ip) {
        if ("127.0.0.1".equals(ip) || "localhost".equals(ip)) return true;
        try {
            String[] parts = ip.split("\\.");
            if (parts.length != 4) return false;
            int a = Integer.parseInt(parts[0]);
            int b = Integer.parseInt(parts[1]);
            return a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
