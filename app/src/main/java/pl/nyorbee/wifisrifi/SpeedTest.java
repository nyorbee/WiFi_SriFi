package pl.nyorbee.wifisrifi;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Test prędkości M-Lab NDT7 (https://www.measurementlab.net/tests/ndt/).
 * Bez bibliotek: własny, minimalny klient WebSocket i parser JSON.
 * Serwer wybiera usługa Locate M-Lab (najbliższy, automatycznie).
 */
public class SpeedTest implements Runnable {

    /** Odbiorca zdarzeń; każde zdarzenie to gotowy JSON. */
    public interface Listener { void onEvent(String json); }

    static String locateUrl = "https://locate.measurementlab.net/v2/nearest/ndt/ndt7";
    static final String PROTO = "net.measurementlab.ndt.v7";
    static final int CONNECT_MS = 10000;
    static final long TEST_MS = 10000, MAX_MS = 13000;

    private final Listener out;
    private final String userAgent, clientVersion;
    private volatile boolean stopped;
    private volatile Ws current;

    public SpeedTest(Listener out, String clientVersion) {
        this.out = out;
        this.clientVersion = clientVersion;
        this.userAgent = "WiFiSriFi/" + clientVersion + " (Android; ndt7)";
    }

    public void stop() {
        stopped = true;
        Ws w = current;
        if (w != null) w.closeQuietly();
    }

    // ---------------------------------------------------------------- przebieg

    @Override
    public void run() {
        try {
            emit("{\"ev\":\"phase\",\"phase\":\"locate\"}");
            List<Map<String, Object>> servers = locate();
            if (servers.isEmpty()) throw new IOException("no-server");
            double ping = -1, down = -1, up = -1;
            Map<String, Object> used = null;
            IOException last = null;
            // Pobieranie: kolejni kandydaci, dopóki któryś przyjmie połączenie.
            for (Map<String, Object> s : servers) {
                if (stopped) return;
                String u = url(s, "wss:///ndt/v7/download");
                if (u == null) continue;
                try {
                    emit("{\"ev\":\"phase\",\"phase\":\"down\",\"server\":" + serverJson(s) + "}");
                    double[] r = download(u);
                    down = r[0]; ping = r[1]; used = s;
                    break;
                } catch (IOException e) { last = e; }
            }
            if (used == null) throw last != null ? last : new IOException("no-server");
            if (stopped) return;
            String uu = url(used, "wss:///ndt/v7/upload");
            if (uu != null) {
                emit("{\"ev\":\"phase\",\"phase\":\"up\",\"server\":" + serverJson(used) + "}");
                up = upload(uu);
            }
            if (stopped) return;
            emit("{\"ev\":\"done\",\"down\":" + num(down) + ",\"up\":" + num(up) + ",\"ping\":" + num(ping)
                    + ",\"server\":" + serverJson(used) + "}");
        } catch (Exception e) {
            if (!stopped) emit("{\"ev\":\"err\",\"msg\":" + q(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()) + "}");
        } finally {
            current = null;
        }
    }

    private void emit(String json) {
        try { out.onEvent(json); } catch (Exception ignored) { }
    }

    // ---------------------------------------------------------------- Locate

    @SuppressWarnings("unchecked")
    List<Map<String, Object>> locate() throws IOException {
        String u = locateUrl + (locateUrl.contains("?") ? "&" : "?")
                + "client_name=wifisrifi-android&client_version=" + clientVersion;
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(CONNECT_MS);
        c.setReadTimeout(CONNECT_MS);
        c.setRequestProperty("User-Agent", userAgent);
        c.setRequestProperty("Accept", "application/json");
        try {
            int code = c.getResponseCode();
            if (code == 204) throw new IOException("no-capacity");
            if (code == 429) throw new IOException("rate-limit");
            if (code != 200) throw new IOException("locate HTTP " + code);
            String body = readAll(c.getInputStream());
            Object root = Json.parse(body);
            List<Map<String, Object>> res = new ArrayList<>();
            if (root instanceof Map) {
                Object r = ((Map<String, Object>) root).get("results");
                if (r instanceof List) for (Object o : (List<Object>) r) if (o instanceof Map) res.add((Map<String, Object>) o);
            }
            return res;
        } finally {
            c.disconnect();
        }
    }

    @SuppressWarnings("unchecked")
    static String url(Map<String, Object> s, String key) {
        Object u = s.get("urls");
        if (!(u instanceof Map)) return null;
        Object v = ((Map<String, Object>) u).get(key);
        return v instanceof String ? (String) v : null;
    }

    @SuppressWarnings("unchecked")
    static String serverJson(Map<String, Object> s) {
        String city = "", country = "", machine = "";
        if (s != null) {
            Object loc = s.get("location");
            if (loc instanceof Map) {
                Object ci = ((Map<String, Object>) loc).get("city"), co = ((Map<String, Object>) loc).get("country");
                if (ci instanceof String) city = (String) ci;
                if (co instanceof String) country = (String) co;
            }
            if (s.get("machine") instanceof String) machine = (String) s.get("machine");
        }
        return "{\"city\":" + q(city) + ",\"country\":" + q(country) + ",\"machine\":" + q(machine) + "}";
    }

    // ---------------------------------------------------------------- pobieranie

    /** @return {Mb/s, ping w ms (min RTT) albo -1} */
    @SuppressWarnings("unchecked")
    double[] download(String url) throws IOException {
        Ws ws = Ws.connect(url, PROTO, userAgent, CONNECT_MS);
        current = ws;
        long t0 = System.nanoTime(), lastEmit = 0, bytes = 0;
        double minRtt = -1;
        try {
            ws.setTimeout((int) MAX_MS);
            while (!stopped) {
                Ws.Frame f;
                try {
                    f = ws.read(true);
                } catch (EOFException | java.net.SocketException | java.net.SocketTimeoutException e) {
                    break; // serwer zamknął: koniec testu
                }
                if (f == null) break; // ramka zamknięcia
                if (f.binary) bytes += f.length;
                else if (f.text != null) {
                    Object m = Json.parse(f.text);
                    if (m instanceof Map) {
                        Object ti = ((Map<String, Object>) m).get("TCPInfo");
                        if (ti instanceof Map) {
                            double r = Json.num(((Map<String, Object>) ti).get("MinRTT"));
                            if (r > 0) minRtt = minRtt < 0 ? r : Math.min(minRtt, r);
                        }
                    }
                }
                long el = (System.nanoTime() - t0) / 1_000_000;
                if (el - lastEmit >= 250) {
                    lastEmit = el;
                    emit("{\"ev\":\"prog\",\"phase\":\"down\",\"mbps\":" + num(mbps(bytes, el)) + ",\"t\":" + el
                            + (minRtt > 0 ? ",\"ping\":" + num(minRtt / 1000.0) : "") + "}");
                }
                if (el > MAX_MS) break;
            }
            long el = Math.max(1, (System.nanoTime() - t0) / 1_000_000);
            if (bytes == 0) throw new IOException("no-data");
            return new double[]{ mbps(bytes, el), minRtt > 0 ? minRtt / 1000.0 : -1 };
        } finally {
            ws.closeQuietly();
            current = null;
        }
    }

    // ---------------------------------------------------------------- wysyłanie

    @SuppressWarnings("unchecked")
    double upload(String url) throws IOException {
        final Ws ws = Ws.connect(url, PROTO, userAgent, CONNECT_MS);
        current = ws;
        final long t0 = System.nanoTime();
        final double[] server = {-1}; // Mb/s wg pomiaru serwera (TCPInfo.BytesReceived / ElapsedTime)
        Thread reader = new Thread(() -> {
            try {
                ws.setTimeout((int) MAX_MS + 2000);
                while (true) {
                    Ws.Frame f = ws.read(false);
                    if (f == null) break;
                    if (f.text == null) continue;
                    Object m = Json.parse(f.text);
                    if (!(m instanceof Map)) continue;
                    Object ti = ((Map<String, Object>) m).get("TCPInfo");
                    if (!(ti instanceof Map)) continue;
                    double b = Json.num(((Map<String, Object>) ti).get("BytesReceived"));
                    double us = Json.num(((Map<String, Object>) ti).get("ElapsedTime"));
                    if (b > 0 && us > 0) synchronized (server) { server[0] = b * 8 / us; }
                }
            } catch (Exception ignored) { }
        }, "ndt7-up-reader");
        reader.setDaemon(true);
        reader.start();
        long sent = 0, lastEmit = 0;
        int size = 1 << 13;
        byte[] buf = new byte[1 << 20];
        new SecureRandom().nextBytes(buf);
        try {
            while (!stopped) {
                long el = (System.nanoTime() - t0) / 1_000_000;
                if (el >= TEST_MS) break;
                ws.sendBinary(buf, size);
                sent += size;
                if (size < (1 << 20) && size < sent / 16) size <<= 1;
                if (el - lastEmit >= 250) {
                    lastEmit = el;
                    double s; synchronized (server) { s = server[0]; }
                    emit("{\"ev\":\"prog\",\"phase\":\"up\",\"mbps\":" + num(s > 0 ? s : mbps(sent, Math.max(1, el))) + ",\"t\":" + el + "}");
                }
            }
            ws.sendClose();
            try { reader.join(3000); } catch (InterruptedException ignored) { }
        } catch (IOException e) {
            if (stopped) return -1;
            // serwer mógł zamknąć połączenie po 10 s; wynik bierzemy z jego pomiaru
        } finally {
            ws.closeQuietly();
            current = null;
        }
        double s; synchronized (server) { s = server[0]; }
        if (s > 0) return s;
        long el = Math.max(1, (System.nanoTime() - t0) / 1_000_000);
        if (sent == 0) throw new IOException("no-data");
        return mbps(sent, el);
    }

    // ---------------------------------------------------------------- pomocnicze

    static double mbps(long bytes, long ms) { return bytes * 8.0 / (ms * 1000.0); }

    static String num(double d) {
        if (d < 0 || Double.isNaN(d) || Double.isInfinite(d)) return "-1";
        return String.valueOf(Math.round(d * 10) / 10.0);
    }

    static String q(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) > 0) {
            o.write(b, 0, n);
            if (o.size() > (1 << 20)) throw new IOException("too-large");
        }
        return new String(o.toByteArray(), StandardCharsets.UTF_8);
    }

    // ================================================================= WebSocket

    /** Minimalny klient WebSocket (RFC 6455): wss/ws, ramki binarne/tekstowe, ping/pong, close. */
    static class Ws {
        static class Frame { boolean binary; long length; String text; }

        private final Socket sock;
        private final InputStream in;
        private final OutputStream out;
        private final SecureRandom rnd = new SecureRandom();
        private final byte[] skip = new byte[64 * 1024];
        private volatile boolean closed;

        private Ws(Socket s, InputStream in) throws IOException {
            this.sock = s;
            this.in = in;
            this.out = s.getOutputStream();
        }

        static Ws connect(String url, String proto, String ua, int timeoutMs) throws IOException {
            URI u = URI.create(url);
            boolean tls = "wss".equalsIgnoreCase(u.getScheme());
            String host = u.getHost();
            int port = u.getPort() > 0 ? u.getPort() : (tls ? 443 : 80);
            Socket raw = new Socket();
            raw.connect(new InetSocketAddress(host, port), timeoutMs);
            raw.setSoTimeout(timeoutMs);
            raw.setTcpNoDelay(true);
            Socket s = raw;
            if (tls) {
                SSLSocket ssl = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(raw, host, port, true);
                ssl.startHandshake();
                HostnameVerifier hv = HttpsURLConnection.getDefaultHostnameVerifier();
                if (!hv.verify(host, ssl.getSession())) { ssl.close(); throw new IOException("tls-hostname"); }
                s = ssl;
            }
            InputStream in = new BufferedInputStream(s.getInputStream(), 64 * 1024);
            byte[] k = new byte[16];
            new SecureRandom().nextBytes(k);
            String key = b64(k);
            String path = (u.getRawPath() == null || u.getRawPath().isEmpty() ? "/" : u.getRawPath())
                    + (u.getRawQuery() != null ? "?" + u.getRawQuery() : "");
            String req = "GET " + path + " HTTP/1.1\r\n"
                    + "Host: " + host + (u.getPort() > 0 ? ":" + port : "") + "\r\n"
                    + "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Key: " + key + "\r\n"
                    + "Sec-WebSocket-Version: 13\r\n"
                    + "Sec-WebSocket-Protocol: " + proto + "\r\n"
                    + "User-Agent: " + ua + "\r\n\r\n";
            OutputStream o = s.getOutputStream();
            o.write(req.getBytes(StandardCharsets.US_ASCII));
            o.flush();
            // nagłówki odpowiedzi
            ByteArrayOutputStream h = new ByteArrayOutputStream();
            int last4 = 0;
            while (last4 != 0x0D0A0D0A) {
                int c = in.read();
                if (c < 0) throw new EOFException("handshake");
                h.write(c);
                if (h.size() > 16384) throw new IOException("handshake-too-large");
                last4 = (last4 << 8) | c;
            }
            String[] lines = new String(h.toByteArray(), StandardCharsets.ISO_8859_1).split("\r\n");
            if (lines.length == 0 || !lines[0].matches("HTTP/1\\.1 101.*")) {
                s.close();
                throw new IOException("ws " + (lines.length > 0 ? lines[0] : "?"));
            }
            String accept = null;
            for (String l : lines) {
                int i = l.indexOf(':');
                if (i > 0 && l.substring(0, i).trim().equalsIgnoreCase("Sec-WebSocket-Accept")) accept = l.substring(i + 1).trim();
            }
            try {
                MessageDigest sha = MessageDigest.getInstance("SHA-1");
                String want = b64(sha.digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII)));
                if (!want.equals(accept)) { s.close(); throw new IOException("ws-accept"); }
            } catch (java.security.NoSuchAlgorithmException e) { throw new IOException(e); }
            return new Ws(s, in);
        }

        void setTimeout(int ms) throws IOException { sock.setSoTimeout(ms); }

        /**
         * Czyta jedną wiadomość. Dane binarne tylko liczy (nie trzyma w pamięci).
         * @param countBinary true: zwraca też wiadomości binarne (długość); false: pomija je
         * @return ramka albo null po zamknięciu połączenia przez serwer
         */
        Frame read(boolean countBinary) throws IOException {
            ByteArrayOutputStream text = null;
            long binLen = 0;
            int msgOp = -1;
            while (true) {
                int b0 = in.read(), b1 = in.read();
                if (b0 < 0 || b1 < 0) throw new EOFException();
                boolean fin = (b0 & 0x80) != 0;
                int op = b0 & 0x0F;
                boolean masked = (b1 & 0x80) != 0;
                long len = b1 & 0x7F;
                if (len == 126) len = (readByte() << 8) | readByte();
                else if (len == 127) { len = 0; for (int i = 0; i < 8; i++) len = (len << 8) | readByte(); }
                byte[] mask = null;
                if (masked) { mask = new byte[4]; readFully(mask, 4); }
                if (op >= 8) { // ramki sterujące
                    if (len > 125) throw new IOException("ws-control-too-large");
                    byte[] p = new byte[(int) len];
                    readFully(p, (int) len);
                    if (mask != null) for (int i = 0; i < p.length; i++) p[i] ^= mask[i & 3];
                    if (op == 8) { sendFrame(8, p, p.length); closed = true; return null; }
                    if (op == 9) sendFrame(10, p, p.length);
                    continue;
                }
                if (op != 0) msgOp = op;
                if (msgOp == 1) {
                    if (text == null) text = new ByteArrayOutputStream();
                    if (text.size() + len > (1 << 20)) throw new IOException("ws-text-too-large");
                    byte[] p = new byte[(int) len];
                    readFully(p, (int) len);
                    if (mask != null) for (int i = 0; i < p.length; i++) p[i] ^= mask[i & 3];
                    text.write(p, 0, p.length);
                } else {
                    long left = len;
                    while (left > 0) {
                        int n = in.read(skip, 0, (int) Math.min(skip.length, left));
                        if (n < 0) throw new EOFException();
                        left -= n;
                    }
                    binLen += len;
                }
                if (fin) {
                    Frame f = new Frame();
                    if (msgOp == 1) { f.text = new String(text.toByteArray(), StandardCharsets.UTF_8); return f; }
                    if (msgOp == 2 && countBinary) { f.binary = true; f.length = binLen; return f; }
                    text = null; binLen = 0; msgOp = -1;
                }
            }
        }

        void sendBinary(byte[] data, int len) throws IOException { sendFrame(2, data, len); }

        void sendClose() throws IOException {
            if (closed) return;
            sendFrame(8, new byte[]{0x03, (byte) 0xE8}, 2); // 1000 = normalne zamknięcie
        }

        private final byte[] maskBuf = new byte[64 * 1024];

        private synchronized void sendFrame(int op, byte[] data, int len) throws IOException {
            if (closed && op != 8) throw new IOException("ws-closed");
            ByteArrayOutputStream h = new ByteArrayOutputStream(14);
            h.write(0x80 | op);
            if (len < 126) h.write(0x80 | len);
            else if (len < 65536) { h.write(0x80 | 126); h.write(len >>> 8); h.write(len & 0xFF); }
            else { h.write(0x80 | 127); for (int i = 7; i >= 0; i--) h.write((int) (((long) len >>> (8 * i)) & 0xFF)); }
            byte[] m = new byte[4];
            rnd.nextBytes(m);
            h.write(m, 0, 4);
            out.write(h.toByteArray());
            for (int off = 0; off < len; off += maskBuf.length) {
                int n = Math.min(maskBuf.length, len - off);
                for (int i = 0; i < n; i++) maskBuf[i] = (byte) (data[off + i] ^ m[(off + i) & 3]);
                out.write(maskBuf, 0, n);
            }
            out.flush();
        }

        void closeQuietly() {
            closed = true;
            try { sock.close(); } catch (IOException ignored) { }
        }

        private int readByte() throws IOException {
            int b = in.read();
            if (b < 0) throw new EOFException();
            return b;
        }

        private void readFully(byte[] b, int len) throws IOException {
            int off = 0;
            while (off < len) {
                int n = in.read(b, off, len - off);
                if (n < 0) throw new EOFException();
                off += n;
            }
        }

        static String b64(byte[] d) {
            final String A = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < d.length; i += 3) {
                int n = (d[i] & 0xFF) << 16 | (i + 1 < d.length ? (d[i + 1] & 0xFF) << 8 : 0) | (i + 2 < d.length ? d[i + 2] & 0xFF : 0);
                s.append(A.charAt(n >> 18 & 63)).append(A.charAt(n >> 12 & 63));
                s.append(i + 1 < d.length ? A.charAt(n >> 6 & 63) : '=');
                s.append(i + 2 < d.length ? A.charAt(n & 63) : '=');
            }
            return s.toString();
        }
    }

    // ================================================================= JSON

    /** Minimalny parser JSON: Map, List, String, Double, Boolean, null. */
    static class Json {
        private final String s;
        private int i;

        private Json(String s) { this.s = s; }

        static Object parse(String s) {
            try {
                Json j = new Json(s);
                j.ws();
                return j.value();
            } catch (RuntimeException e) {
                return null;
            }
        }

        static double num(Object o) { return o instanceof Number ? ((Number) o).doubleValue() : -1; }

        private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

        private Object value() {
            ws();
            char c = s.charAt(i);
            if (c == '{') {
                i++;
                Map<String, Object> m = new LinkedHashMap<>();
                ws();
                if (s.charAt(i) == '}') { i++; return m; }
                while (true) {
                    ws();
                    String k = str();
                    ws();
                    if (s.charAt(i++) != ':') throw new IllegalStateException();
                    m.put(k, value());
                    ws();
                    char d = s.charAt(i++);
                    if (d == '}') return m;
                    if (d != ',') throw new IllegalStateException();
                }
            }
            if (c == '[') {
                i++;
                List<Object> l = new ArrayList<>();
                ws();
                if (s.charAt(i) == ']') { i++; return l; }
                while (true) {
                    l.add(value());
                    ws();
                    char d = s.charAt(i++);
                    if (d == ']') return l;
                    if (d != ',') throw new IllegalStateException();
                }
            }
            if (c == '"') return str();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            int st = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            return Double.parseDouble(s.substring(st, i));
        }

        private String str() {
            if (s.charAt(i++) != '"') throw new IllegalStateException();
            StringBuilder b = new StringBuilder();
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') return b.toString();
                if (c != '\\') { b.append(c); continue; }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': b.append('\n'); break;
                    case 't': b.append('\t'); break;
                    case 'r': b.append('\r'); break;
                    case 'b': b.append('\b'); break;
                    case 'f': b.append('\f'); break;
                    case 'u': b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                    default: b.append(e);
                }
            }
        }
    }
}
